package io.javasage.doc.viewmodel;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * View model for class-level documentation.
 *
 * <p>Provides a presentation-friendly view of class data for templates.
 *
 * @since 1.0.0
 */
public class ClassViewModel {

    private final ClassInfo classInfo;

    /**
     * Creates a ClassViewModel from ClassInfo.
     *
     * @param classInfo the class information
     */
    public ClassViewModel(ClassInfo classInfo) {
        this.classInfo = classInfo;
    }

    /**
     * Gets the simple class name.
     *
     * @return the class name
     */
    public String getName() {
        return classInfo.getName();
    }

    /**
     * Gets the fully qualified class name.
     *
     * @return the qualified name
     */
    public String getQualifiedName() {
        return classInfo.getQualifiedName();
    }

    /**
     * Gets the package name.
     *
     * @return the package name
     */
    public String getPackageName() {
        return classInfo.getPackageName();
    }

    /**
     * Gets the class type (class, interface, enum).
     *
     * @return the type string
     */
    public String getType() {
        if (classInfo.isInterface()) return "interface";
        if (classInfo.isEnum()) return "enum";
        if (classInfo.isAbstract()) return "abstract class";
        return "class";
    }

    /**
     * Checks if this is an interface.
     *
     * @return true if interface
     */
    public boolean isInterface() {
        return classInfo.isInterface();
    }

    /**
     * Checks if this is an enum.
     *
     * @return true if enum
     */
    public boolean isEnum() {
        return classInfo.isEnum();
    }

    /**
     * Checks if this is abstract.
     *
     * @return true if abstract
     */
    public boolean isAbstract() {
        return classInfo.isAbstract();
    }

    /**
     * Gets the visibility modifier.
     *
     * @return the visibility
     */
    public String getVisibility() {
        return classInfo.getVisibility();
    }

    /**
     * Gets the superclass name.
     *
     * @return the superclass, or null if none
     */
    public String getSuperClass() {
        String superClass = classInfo.getSuperClass();
        return "Object".equals(superClass) ? null : superClass;
    }

    /**
     * Gets implemented interfaces.
     *
     * @return list of interface names
     */
    public List<String> getInterfaces() {
        return classInfo.getInterfaces();
    }

    /**
     * Gets the Javadoc comment.
     *
     * @return the javadoc, or empty string if none
     */
    public String getJavadoc() {
        String javadoc = classInfo.getJavadoc();
        return javadoc != null ? javadoc : "";
    }

    /**
     * Gets a short description from the Javadoc.
     *
     * @return the first sentence of the javadoc
     */
    public String getShortDescription() {
        String javadoc = getJavadoc();
        if (javadoc.isEmpty()) return "";

        // Get first sentence
        int dotPos = javadoc.indexOf('.');
        if (dotPos > 0 && dotPos < 200) {
            return javadoc.substring(0, dotPos + 1);
        }
        return javadoc.length() > 200 ? javadoc.substring(0, 200) + "..." : javadoc;
    }

    /**
     * Gets all fields.
     *
     * @return the fields
     */
    public List<FieldViewModel> getFields() {
        return classInfo.getFields().stream()
            .map(FieldViewModel::new)
            .collect(Collectors.toList());
    }

    /**
     * Gets public fields only.
     *
     * @return the public fields
     */
    public List<FieldViewModel> getPublicFields() {
        return classInfo.getFields().stream()
            .filter(f -> "public".equals(f.getVisibility()))
            .map(FieldViewModel::new)
            .collect(Collectors.toList());
    }

    /**
     * Gets all methods.
     *
     * @return the methods
     */
    public List<MethodViewModel> getMethods() {
        return classInfo.getMethods().stream()
            .map(MethodViewModel::new)
            .collect(Collectors.toList());
    }

    /**
     * Gets public methods only.
     *
     * @return the public methods
     */
    public List<MethodViewModel> getPublicMethods() {
        return classInfo.getMethods().stream()
            .filter(m -> "public".equals(m.getVisibility()))
            .map(MethodViewModel::new)
            .collect(Collectors.toList());
    }

    /**
     * Gets constructors.
     *
     * @return the constructors
     */
    public List<MethodViewModel> getConstructors() {
        return classInfo.getConstructors().stream()
            .map(MethodViewModel::new)
            .collect(Collectors.toList());
    }

    /**
     * Gets type parameters (generics).
     *
     * @return the type parameters
     */
    public List<String> getTypeParameters() {
        return classInfo.getTypeParameters();
    }

    /**
     * Gets the file path containing this class.
     *
     * @return the file path
     */
    public String getFilePath() {
        String path = classInfo.getFilePath();
        return path != null ? path : "";
    }

    /**
     * Gets the file name for this class's documentation.
     *
     * @return the documentation file name
     */
    public String getDocFileName() {
        return classInfo.getName() + ".html";
    }

    /**
     * Gets the anchor ID for linking.
     *
     * @return the anchor ID
     */
    public String getAnchorId() {
        return classInfo.getQualifiedName().replace(".", "_");
    }

    /**
     * Converts to a map for template rendering.
     *
     * @return the map representation
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", getName());
        map.put("qualifiedName", getQualifiedName());
        map.put("packageName", getPackageName());
        map.put("type", getType());
        map.put("isInterface", isInterface());
        map.put("isEnum", isEnum());
        map.put("isAbstract", isAbstract());
        map.put("visibility", getVisibility());
        map.put("superClass", getSuperClass());
        map.put("interfaces", getInterfaces());
        map.put("javadoc", getJavadoc());
        map.put("shortDescription", getShortDescription());
        map.put("typeParameters", getTypeParameters());
        map.put("filePath", getFilePath());
        map.put("docFileName", getDocFileName());
        map.put("anchorId", getAnchorId());
        map.put("fields", getFields().stream().map(FieldViewModel::toMap).collect(Collectors.toList()));
        map.put("methods", getMethods().stream().map(MethodViewModel::toMap).collect(Collectors.toList()));
        map.put("constructors", getConstructors().stream().map(MethodViewModel::toMap).collect(Collectors.toList()));
        return map;
    }

    /**
     * View model for field information.
     */
    public static class FieldViewModel {
        private final FieldInfo field;

        public FieldViewModel(FieldInfo field) {
            this.field = field;
        }

        public String getName() { return field.getName(); }
        public String getType() { return field.getType(); }
        public String getVisibility() { return field.getVisibility(); }
        public boolean isStatic() { return field.isStatic(); }
        public boolean isFinal() { return field.isFinal(); }
        public String getJavadoc() { return field.getJavadoc() != null ? field.getJavadoc() : ""; }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("name", getName());
            map.put("type", getType());
            map.put("visibility", getVisibility());
            map.put("isStatic", isStatic());
            map.put("isFinal", isFinal());
            map.put("javadoc", getJavadoc());
            return map;
        }
    }

    /**
     * View model for method information.
     */
    public static class MethodViewModel {
        private final MethodInfo method;

        public MethodViewModel(MethodInfo method) {
            this.method = method;
        }

        public String getName() { return method.getName(); }
        public String getReturnType() { return method.getReturnType(); }
        public String getVisibility() { return method.getVisibility(); }
        public boolean isStatic() { return method.isStatic(); }
        public boolean isAbstract() { return method.isAbstract(); }
        public boolean isFinal() { return method.isFinal(); }
        public String getJavadoc() { return method.getJavadoc() != null ? method.getJavadoc() : ""; }

        public List<Map<String, String>> getParameters() {
            return method.getParameters().stream()
                .map(p -> Map.of("name", p.getName(), "type", p.getType()))
                .collect(Collectors.toList());
        }

        public String getParameterString() {
            return method.getParameters().stream()
                .map(p -> p.getType() + " " + p.getName())
                .collect(Collectors.joining(", "));
        }

        public List<String> getExceptions() {
            return method.getThrownExceptions();
        }

        public String getSignature() {
            StringBuilder sb = new StringBuilder();
            sb.append(getVisibility()).append(" ");
            if (isStatic()) sb.append("static ");
            if (isAbstract()) sb.append("abstract ");
            sb.append(getReturnType()).append(" ");
            sb.append(getName()).append("(");
            sb.append(getParameterString());
            sb.append(")");
            if (!getExceptions().isEmpty()) {
                sb.append(" throws ").append(String.join(", ", getExceptions()));
            }
            return sb.toString();
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("name", getName());
            map.put("returnType", getReturnType());
            map.put("visibility", getVisibility());
            map.put("isStatic", isStatic());
            map.put("isAbstract", isAbstract());
            map.put("isFinal", isFinal());
            map.put("javadoc", getJavadoc());
            map.put("parameters", getParameters());
            map.put("parameterString", getParameterString());
            map.put("exceptions", getExceptions());
            map.put("signature", getSignature());
            return map;
        }
    }
}
