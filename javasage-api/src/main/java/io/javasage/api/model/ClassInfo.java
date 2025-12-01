package io.javasage.api.model;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Information about a Java class, interface, enum, or record.
 *
 * <p>This is an immutable value object representing a type declaration.
 *
 * @since 1.0.0
 */
public final class ClassInfo {

    private final String name;
    private final String qualifiedName;
    private final String packageName;
    private final ClassType classType;
    private final Set<Modifier> modifiers;
    private final List<String> annotations;
    private final String superClass;
    private final List<String> interfaces;
    private final List<String> typeParameters;
    private final List<FieldInfo> fields;
    private final List<MethodInfo> methods;
    private final List<MethodInfo> constructors;
    private final List<ClassInfo> innerClasses;
    private final String javadoc;
    private final String generatedSummary;
    private final String sourceCode;

    private ClassInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.qualifiedName = Objects.requireNonNull(builder.qualifiedName, "qualifiedName must not be null");
        this.packageName = builder.packageName != null ? builder.packageName : "";
        this.classType = Objects.requireNonNull(builder.classType, "classType must not be null");
        this.modifiers = builder.modifiers != null ? Set.copyOf(builder.modifiers) : Set.of();
        this.annotations = builder.annotations != null ? List.copyOf(builder.annotations) : List.of();
        this.superClass = builder.superClass;
        this.interfaces = builder.interfaces != null ? List.copyOf(builder.interfaces) : List.of();
        this.typeParameters = builder.typeParameters != null ? List.copyOf(builder.typeParameters) : List.of();
        this.fields = builder.fields != null ? List.copyOf(builder.fields) : List.of();
        this.methods = builder.methods != null ? List.copyOf(builder.methods) : List.of();
        this.constructors = builder.constructors != null ? List.copyOf(builder.constructors) : List.of();
        this.innerClasses = builder.innerClasses != null ? List.copyOf(builder.innerClasses) : List.of();
        this.javadoc = builder.javadoc;
        this.generatedSummary = builder.generatedSummary;
        this.sourceCode = builder.sourceCode;
    }

    /**
     * Creates a new builder for ClassInfo.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public String getQualifiedName() {
        return qualifiedName;
    }

    public String getPackageName() {
        return packageName;
    }

    public ClassType getClassType() {
        return classType;
    }

    public Set<Modifier> getModifiers() {
        return modifiers;
    }

    public List<String> getAnnotations() {
        return annotations;
    }

    public String getSuperClass() {
        return superClass;
    }

    public List<String> getInterfaces() {
        return interfaces;
    }

    public List<String> getTypeParameters() {
        return typeParameters;
    }

    public List<FieldInfo> getFields() {
        return fields;
    }

    public List<MethodInfo> getMethods() {
        return methods;
    }

    public List<MethodInfo> getConstructors() {
        return constructors;
    }

    public List<ClassInfo> getInnerClasses() {
        return innerClasses;
    }

    public String getJavadoc() {
        return javadoc;
    }

    public String getGeneratedSummary() {
        return generatedSummary;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public boolean isClass() {
        return classType == ClassType.CLASS;
    }

    public boolean isInterface() {
        return classType == ClassType.INTERFACE;
    }

    public boolean isEnum() {
        return classType == ClassType.ENUM;
    }

    public boolean isRecord() {
        return classType == ClassType.RECORD;
    }

    public boolean isAnnotation() {
        return classType == ClassType.ANNOTATION;
    }

    public boolean isPublic() {
        return modifiers.contains(Modifier.PUBLIC);
    }

    public boolean isAbstract() {
        return modifiers.contains(Modifier.ABSTRACT);
    }

    public boolean isFinal() {
        return modifiers.contains(Modifier.FINAL);
    }

    /**
     * Returns all methods including constructors.
     *
     * @return all methods and constructors
     */
    public List<MethodInfo> getAllMethods() {
        var allMethods = new java.util.ArrayList<MethodInfo>();
        allMethods.addAll(constructors);
        allMethods.addAll(methods);
        return List.copyOf(allMethods);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ClassInfo classInfo = (ClassInfo) o;
        return Objects.equals(qualifiedName, classInfo.qualifiedName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(qualifiedName);
    }

    @Override
    public String toString() {
        return qualifiedName;
    }

    /**
     * Builder for creating ClassInfo instances.
     */
    public static final class Builder {
        private String name;
        private String qualifiedName;
        private String packageName;
        private ClassType classType;
        private Set<Modifier> modifiers;
        private List<String> annotations;
        private String superClass;
        private List<String> interfaces;
        private List<String> typeParameters;
        private List<FieldInfo> fields;
        private List<MethodInfo> methods;
        private List<MethodInfo> constructors;
        private List<ClassInfo> innerClasses;
        private String javadoc;
        private String generatedSummary;
        private String sourceCode;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder qualifiedName(String qualifiedName) {
            this.qualifiedName = qualifiedName;
            return this;
        }

        public Builder packageName(String packageName) {
            this.packageName = packageName;
            return this;
        }

        public Builder classType(ClassType classType) {
            this.classType = classType;
            return this;
        }

        public Builder modifiers(Set<Modifier> modifiers) {
            this.modifiers = modifiers;
            return this;
        }

        public Builder annotations(List<String> annotations) {
            this.annotations = annotations;
            return this;
        }

        public Builder superClass(String superClass) {
            this.superClass = superClass;
            return this;
        }

        public Builder interfaces(List<String> interfaces) {
            this.interfaces = interfaces;
            return this;
        }

        public Builder typeParameters(List<String> typeParameters) {
            this.typeParameters = typeParameters;
            return this;
        }

        public Builder fields(List<FieldInfo> fields) {
            this.fields = fields;
            return this;
        }

        public Builder methods(List<MethodInfo> methods) {
            this.methods = methods;
            return this;
        }

        public Builder constructors(List<MethodInfo> constructors) {
            this.constructors = constructors;
            return this;
        }

        public Builder innerClasses(List<ClassInfo> innerClasses) {
            this.innerClasses = innerClasses;
            return this;
        }

        public Builder javadoc(String javadoc) {
            this.javadoc = javadoc;
            return this;
        }

        public Builder generatedSummary(String generatedSummary) {
            this.generatedSummary = generatedSummary;
            return this;
        }

        public Builder sourceCode(String sourceCode) {
            this.sourceCode = sourceCode;
            return this;
        }

        public ClassInfo build() {
            return new ClassInfo(this);
        }
    }
}
