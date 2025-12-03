package io.javasage.core.parser;

import io.javasage.api.model.ClassInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Resolves type references and symbols in Java code.
 *
 * <p>The symbol resolver helps resolve simple type names to their
 * fully qualified names based on imports and package context.
 *
 * @since 1.0.0
 */
public class SymbolResolver {

    private static final Logger log = LoggerFactory.getLogger(SymbolResolver.class);

    private static final Set<String> JAVA_LANG_TYPES = Set.of(
            "Object", "String", "Integer", "Long", "Double", "Float", "Boolean",
            "Byte", "Short", "Character", "Void", "Number", "Class", "Enum",
            "Exception", "RuntimeException", "Throwable", "Error",
            "StringBuilder", "StringBuffer", "System", "Thread", "Runnable",
            "Comparable", "Cloneable", "Iterable", "AutoCloseable"
    );

    private static final Set<String> PRIMITIVE_TYPES = Set.of(
            "int", "long", "double", "float", "boolean", "byte", "short", "char", "void"
    );

    private final Map<String, String> typeMapping;
    private final Map<String, ClassInfo> projectClasses;

    /**
     * Creates a new SymbolResolver.
     */
    public SymbolResolver() {
        this.typeMapping = new HashMap<>();
        this.projectClasses = new HashMap<>();
    }

    /**
     * Creates a SymbolResolver initialized with project classes.
     *
     * @param classes the project classes for resolution
     */
    public SymbolResolver(List<ClassInfo> classes) {
        this();
        for (ClassInfo cls : classes) {
            registerClass(cls);
        }
    }

    /**
     * Registers a class for symbol resolution.
     *
     * @param classInfo the class to register
     */
    public void registerClass(ClassInfo classInfo) {
        projectClasses.put(classInfo.getQualifiedName(), classInfo);
        projectClasses.put(classInfo.getName(), classInfo);

        typeMapping.put(classInfo.getName(), classInfo.getQualifiedName());
    }

    /**
     * Registers an import for symbol resolution.
     *
     * @param importStatement the import statement (e.g., "java.util.List")
     */
    public void registerImport(String importStatement) {
        if (importStatement.endsWith(".*")) {
            // Wildcard import - can't resolve without more info
            return;
        }

        int lastDot = importStatement.lastIndexOf('.');
        if (lastDot > 0) {
            String simpleName = importStatement.substring(lastDot + 1);
            typeMapping.put(simpleName, importStatement);
        }
    }

    /**
     * Resolves a type name to its fully qualified name.
     *
     * @param typeName       the type name to resolve
     * @param currentPackage the current package context
     * @return the resolved fully qualified name, or the original if not resolvable
     */
    public String resolve(String typeName, String currentPackage) {
        // Handle null/empty
        if (typeName == null || typeName.isEmpty()) {
            return typeName;
        }

        // Handle arrays
        String arraysSuffix = "";
        while (typeName.endsWith("[]")) {
            arraysSuffix += "[]";
            typeName = typeName.substring(0, typeName.length() - 2);
        }

        // Handle generics
        String genericPart = "";
        int genericStart = typeName.indexOf('<');
        if (genericStart > 0) {
            genericPart = typeName.substring(genericStart);
            typeName = typeName.substring(0, genericStart);
        }

        // Resolve the base type
        String resolved = resolveBasicType(typeName, currentPackage);

        return resolved + genericPart + arraysSuffix;
    }

    private String resolveBasicType(String typeName, String currentPackage) {
        // Primitives
        if (PRIMITIVE_TYPES.contains(typeName)) {
            return typeName;
        }

        // Already qualified
        if (typeName.contains(".")) {
            return typeName;
        }

        // java.lang types
        if (JAVA_LANG_TYPES.contains(typeName)) {
            return "java.lang." + typeName;
        }

        // Check imports/mappings
        if (typeMapping.containsKey(typeName)) {
            return typeMapping.get(typeName);
        }

        // Check same package
        if (currentPackage != null && !currentPackage.isEmpty()) {
            String samePackageType = currentPackage + "." + typeName;
            if (projectClasses.containsKey(samePackageType)) {
                return samePackageType;
            }
        }

        // Check project classes
        ClassInfo projectClass = projectClasses.get(typeName);
        if (projectClass != null) {
            return projectClass.getQualifiedName();
        }

        // Can't resolve - return as-is
        return typeName;
    }

    /**
     * Resolves generic type parameters to their fully qualified names.
     *
     * @param type           the full type including generics
     * @param currentPackage the current package context
     * @return the resolved type
     */
    public String resolveWithGenerics(String type, String currentPackage) {
        if (type == null || !type.contains("<")) {
            return resolve(type, currentPackage);
        }

        StringBuilder result = new StringBuilder();
        StringBuilder current = new StringBuilder();
        int depth = 0;

        for (char c : type.toCharArray()) {
            if (c == '<') {
                if (depth == 0) {
                    result.append(resolve(current.toString(), currentPackage));
                    result.append('<');
                    current = new StringBuilder();
                } else {
                    current.append(c);
                }
                depth++;
            } else if (c == '>') {
                depth--;
                if (depth == 0) {
                    result.append(resolveWithGenerics(current.toString(), currentPackage));
                    result.append('>');
                    current = new StringBuilder();
                } else {
                    current.append(c);
                }
            } else if (c == ',' && depth == 1) {
                result.append(resolveWithGenerics(current.toString().trim(), currentPackage));
                result.append(", ");
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }

        if (!current.isEmpty()) {
            result.append(resolve(current.toString(), currentPackage));
        }

        return result.toString();
    }

    /**
     * Finds a class by name.
     *
     * @param name the class name (simple or qualified)
     * @return the class info, or empty if not found
     */
    public Optional<ClassInfo> findClass(String name) {
        return Optional.ofNullable(projectClasses.get(name));
    }

    /**
     * Gets all classes that extend or implement a given type.
     *
     * @param typeName the type to search for
     * @return list of classes that extend or implement the type
     */
    public List<ClassInfo> findSubtypes(String typeName) {
        String resolvedType = resolve(typeName, "");

        return projectClasses.values().stream()
                .filter(cls -> {
                    // Check superclass
                    if (cls.getSuperClass() != null) {
                        String superResolved = resolve(cls.getSuperClass(), cls.getPackageName());
                        if (superResolved.equals(resolvedType) ||
                                superResolved.endsWith("." + typeName)) {
                            return true;
                        }
                    }
                    // Check interfaces
                    for (String iface : cls.getInterfaces()) {
                        String ifaceResolved = resolve(iface, cls.getPackageName());
                        if (ifaceResolved.equals(resolvedType) ||
                                ifaceResolved.endsWith("." + typeName)) {
                            return true;
                        }
                    }
                    return false;
                })
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Gets all types that a class depends on.
     *
     * @param classInfo the class to analyze
     * @return set of dependent type names
     */
    public Set<String> getDependencies(ClassInfo classInfo) {
        Set<String> dependencies = new HashSet<>();
        String packageName = classInfo.getPackageName();

        // Superclass
        if (classInfo.getSuperClass() != null) {
            dependencies.add(resolve(classInfo.getSuperClass(), packageName));
        }

        // Interfaces
        for (String iface : classInfo.getInterfaces()) {
            dependencies.add(resolve(iface, packageName));
        }

        // Field types
        classInfo.getFields().forEach(field ->
                dependencies.add(resolve(field.getType(), packageName)));

        // Method return types and parameters
        classInfo.getMethods().forEach(method -> {
            if (method.getReturnType() != null) {
                dependencies.add(resolve(method.getReturnType(), packageName));
            }
            method.getParameters().forEach(param ->
                    dependencies.add(resolve(param.getType(), packageName)));
            method.getThrownExceptions().forEach(ex ->
                    dependencies.add(resolve(ex, packageName)));
        });

        // Constructor parameters
        classInfo.getConstructors().forEach(constructor -> {
            constructor.getParameters().forEach(param ->
                    dependencies.add(resolve(param.getType(), packageName)));
            constructor.getThrownExceptions().forEach(ex ->
                    dependencies.add(resolve(ex, packageName)));
        });

        // Remove primitives and self
        dependencies.removeIf(d -> PRIMITIVE_TYPES.contains(d) || d.equals(classInfo.getQualifiedName()));

        return dependencies;
    }

    /**
     * Clears all registered types and imports.
     */
    public void clear() {
        typeMapping.clear();
        projectClasses.clear();
    }

    /**
     * Gets the simple name from a fully qualified name.
     *
     * @param qualifiedName the qualified name
     * @return the simple name
     */
    public static String getSimpleName(String qualifiedName) {
        if (qualifiedName == null) {
            return null;
        }
        int lastDot = qualifiedName.lastIndexOf('.');
        int genericStart = qualifiedName.indexOf('<');
        if (genericStart >= 0 && genericStart < lastDot) {
            qualifiedName = qualifiedName.substring(0, genericStart);
            lastDot = qualifiedName.lastIndexOf('.');
        }
        return lastDot >= 0 ? qualifiedName.substring(lastDot + 1) : qualifiedName;
    }

    /**
     * Gets the package name from a fully qualified name.
     *
     * @param qualifiedName the qualified name
     * @return the package name, or empty string for default package
     */
    public static String getPackageName(String qualifiedName) {
        if (qualifiedName == null) {
            return "";
        }
        int lastDot = qualifiedName.lastIndexOf('.');
        return lastDot >= 0 ? qualifiedName.substring(0, lastDot) : "";
    }
}
