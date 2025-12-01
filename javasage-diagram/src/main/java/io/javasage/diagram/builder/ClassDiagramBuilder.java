package io.javasage.diagram.builder;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.diagram.common.DiagramBuilder;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Builds class diagrams showing class relationships.
 *
 * <p>Generates PlantUML class diagrams with inheritance,
 * composition, and dependency relationships.
 *
 * @since 1.0.0
 */
public class ClassDiagramBuilder implements DiagramBuilder {

    private boolean showFields = true;
    private boolean showMethods = true;
    private boolean showVisibility = true;
    private boolean showRelationships = true;
    private int maxMethodsPerClass = 10;
    private Set<String> packageFilter = new HashSet<>();

    /**
     * Creates a new ClassDiagramBuilder with default settings.
     */
    public ClassDiagramBuilder() {
    }

    /**
     * Sets whether to show fields.
     *
     * @param show true to show fields
     * @return this builder
     */
    public ClassDiagramBuilder showFields(boolean show) {
        this.showFields = show;
        return this;
    }

    /**
     * Sets whether to show methods.
     *
     * @param show true to show methods
     * @return this builder
     */
    public ClassDiagramBuilder showMethods(boolean show) {
        this.showMethods = show;
        return this;
    }

    /**
     * Sets whether to show visibility modifiers.
     *
     * @param show true to show visibility
     * @return this builder
     */
    public ClassDiagramBuilder showVisibility(boolean show) {
        this.showVisibility = show;
        return this;
    }

    /**
     * Sets the maximum methods to show per class.
     *
     * @param max the maximum count
     * @return this builder
     */
    public ClassDiagramBuilder maxMethods(int max) {
        this.maxMethodsPerClass = max;
        return this;
    }

    /**
     * Filters to only include specific packages.
     *
     * @param packages the packages to include
     * @return this builder
     */
    public ClassDiagramBuilder filterPackages(String... packages) {
        this.packageFilter.addAll(Arrays.asList(packages));
        return this;
    }

    @Override
    public String build(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("@startuml\n");
        sb.append("!theme plain\n");
        sb.append("skinparam classAttributeIconSize 0\n");
        sb.append("skinparam classFontStyle bold\n\n");

        List<ClassInfo> classes = filterClasses(result.getClasses());
        Set<String> classNames = classes.stream()
            .map(ClassInfo::getQualifiedName)
            .collect(Collectors.toSet());

        // Group by package
        Map<String, List<ClassInfo>> byPackage = classes.stream()
            .collect(Collectors.groupingBy(ClassInfo::getPackageName));

        // Generate packages
        for (Map.Entry<String, List<ClassInfo>> entry : byPackage.entrySet()) {
            String pkg = entry.getKey();
            if (!pkg.isEmpty()) {
                sb.append("package ").append(pkg).append(" {\n");
            }

            for (ClassInfo cls : entry.getValue()) {
                generateClass(sb, cls, "  ");
            }

            if (!pkg.isEmpty()) {
                sb.append("}\n\n");
            }
        }

        // Generate relationships
        if (showRelationships) {
            sb.append("\n' Relationships\n");
            for (ClassInfo cls : classes) {
                generateRelationships(sb, cls, classNames);
            }
        }

        sb.append("@enduml\n");
        return sb.toString();
    }

    private List<ClassInfo> filterClasses(List<ClassInfo> classes) {
        if (packageFilter.isEmpty()) {
            return classes;
        }
        return classes.stream()
            .filter(cls -> packageFilter.stream()
                .anyMatch(pkg -> cls.getPackageName().startsWith(pkg)))
            .collect(Collectors.toList());
    }

    private void generateClass(StringBuilder sb, ClassInfo cls, String indent) {
        String keyword = cls.isInterface() ? "interface" :
                        cls.isEnum() ? "enum" :
                        cls.isAbstract() ? "abstract class" : "class";

        sb.append(indent).append(keyword).append(" ").append(cls.getName());

        if (!cls.getTypeParameters().isEmpty()) {
            sb.append("<").append(String.join(", ", cls.getTypeParameters())).append(">");
        }
        sb.append(" {\n");

        // Fields
        if (showFields) {
            for (FieldInfo field : cls.getFields()) {
                sb.append(indent).append("  ");
                if (showVisibility) {
                    sb.append(getVisibilitySymbol(field.getVisibility()));
                }
                if (field.isStatic()) {
                    sb.append("{static} ");
                }
                sb.append(field.getName()).append(" : ").append(simplifyType(field.getType()));
                sb.append("\n");
            }
        }

        // Separator
        if (showFields && showMethods && !cls.getFields().isEmpty() && !cls.getMethods().isEmpty()) {
            sb.append(indent).append("  --\n");
        }

        // Methods
        if (showMethods) {
            List<MethodInfo> methods = cls.getMethods();
            int count = 0;
            for (MethodInfo method : methods) {
                if (count >= maxMethodsPerClass) {
                    sb.append(indent).append("  ...\n");
                    break;
                }
                sb.append(indent).append("  ");
                if (showVisibility) {
                    sb.append(getVisibilitySymbol(method.getVisibility()));
                }
                if (method.isStatic()) {
                    sb.append("{static} ");
                }
                if (method.isAbstract()) {
                    sb.append("{abstract} ");
                }
                sb.append(method.getName()).append("(");
                sb.append(method.getParameters().stream()
                    .map(p -> simplifyType(p.getType()))
                    .collect(Collectors.joining(", ")));
                sb.append(")");
                if (method.getReturnType() != null && !method.getReturnType().equals("void")) {
                    sb.append(" : ").append(simplifyType(method.getReturnType()));
                }
                sb.append("\n");
                count++;
            }
        }

        sb.append(indent).append("}\n");
    }

    private void generateRelationships(StringBuilder sb, ClassInfo cls, Set<String> classNames) {
        String name = cls.getName();

        // Inheritance
        if (cls.getSuperClass() != null && !cls.getSuperClass().equals("Object")) {
            String superName = simplifyType(cls.getSuperClass());
            if (shouldShowRelationship(cls.getSuperClass(), classNames)) {
                sb.append(superName).append(" <|-- ").append(name).append("\n");
            }
        }

        // Interfaces
        for (String iface : cls.getInterfaces()) {
            String ifaceName = simplifyType(iface);
            if (shouldShowRelationship(iface, classNames)) {
                sb.append(ifaceName).append(" <|.. ").append(name).append("\n");
            }
        }

        // Composition/Dependencies (from fields)
        Set<String> fieldTypes = new HashSet<>();
        for (FieldInfo field : cls.getFields()) {
            String fieldType = extractBaseType(field.getType());
            if (!fieldTypes.contains(fieldType) && shouldShowRelationship(fieldType, classNames)) {
                fieldTypes.add(fieldType);
                String simpleName = simplifyType(fieldType);
                sb.append(name).append(" --> ").append(simpleName).append("\n");
            }
        }
    }

    private boolean shouldShowRelationship(String type, Set<String> classNames) {
        String base = extractBaseType(type);
        return classNames.contains(base) ||
               classNames.stream().anyMatch(cn -> cn.endsWith("." + base));
    }

    private String getVisibilitySymbol(String visibility) {
        return switch (visibility.toLowerCase()) {
            case "public" -> "+";
            case "private" -> "-";
            case "protected" -> "#";
            default -> "~";
        };
    }

    private String simplifyType(String type) {
        if (type == null) return "";
        int dot = type.lastIndexOf('.');
        int generic = type.indexOf('<');
        if (generic > 0 && (dot < 0 || dot > generic)) {
            return type.substring(0, generic);
        }
        return dot >= 0 ? type.substring(dot + 1) : type;
    }

    private String extractBaseType(String type) {
        if (type == null) return "";
        // Remove array suffix
        type = type.replace("[]", "");
        // Remove generics
        int generic = type.indexOf('<');
        if (generic > 0) {
            type = type.substring(0, generic);
        }
        return type;
    }

    @Override
    public String getType() {
        return "class";
    }

    @Override
    public String getFileExtension() {
        return "puml";
    }
}
