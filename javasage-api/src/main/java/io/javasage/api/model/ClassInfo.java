package io.javasage.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Information about a Java class, interface, enum, or record.
 *
 * <p>This is an immutable value object representing a type declaration.
 * Use {@link #builder()} to create new instances or {@link #toBuilder()}
 * to create modified copies.
 *
 * <p>Equality is based on the qualified name only, as this uniquely
 * identifies a type in a Java project.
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
    private final SourceLocation sourceLocation;

    // Cached combined list of all methods (constructors + methods)
    private final List<MethodInfo> allMethods;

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
        this.sourceLocation = builder.sourceLocation;

        // Pre-compute and cache the combined methods list
        List<MethodInfo> combined = new ArrayList<>(this.constructors.size() + this.methods.size());
        combined.addAll(this.constructors);
        combined.addAll(this.methods);
        this.allMethods = List.copyOf(combined);
    }

    /**
     * Creates a new builder for ClassInfo.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a builder pre-populated with this instance's values.
     * Useful for creating modified copies of immutable instances.
     *
     * @return a new builder with current values
     */
    public Builder toBuilder() {
        return new Builder()
                .name(this.name)
                .qualifiedName(this.qualifiedName)
                .packageName(this.packageName)
                .classType(this.classType)
                .modifiers(this.modifiers.isEmpty() ? null : Set.copyOf(this.modifiers))
                .annotations(this.annotations.isEmpty() ? null : new ArrayList<>(this.annotations))
                .superClass(this.superClass)
                .interfaces(this.interfaces.isEmpty() ? null : new ArrayList<>(this.interfaces))
                .typeParameters(this.typeParameters.isEmpty() ? null : new ArrayList<>(this.typeParameters))
                .fields(this.fields.isEmpty() ? null : new ArrayList<>(this.fields))
                .methods(this.methods.isEmpty() ? null : new ArrayList<>(this.methods))
                .constructors(this.constructors.isEmpty() ? null : new ArrayList<>(this.constructors))
                .innerClasses(this.innerClasses.isEmpty() ? null : new ArrayList<>(this.innerClasses))
                .javadoc(this.javadoc)
                .generatedSummary(this.generatedSummary)
                .sourceCode(this.sourceCode)
                .sourceLocation(this.sourceLocation);
    }

    /**
     * Returns the simple class name.
     *
     * @return the simple name, never null
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the fully qualified class name.
     *
     * @return the qualified name, never null
     */
    public String getQualifiedName() {
        return qualifiedName;
    }

    /**
     * Returns the package name.
     *
     * @return the package name, empty string for default package
     */
    public String getPackageName() {
        return packageName;
    }

    /**
     * Returns the type of this class declaration.
     *
     * @return the class type, never null
     */
    public ClassType getClassType() {
        return classType;
    }

    /**
     * Returns the class modifiers.
     *
     * @return immutable set of modifiers, never null
     */
    public Set<Modifier> getModifiers() {
        return modifiers;
    }

    /**
     * Returns the annotations on this class.
     *
     * @return immutable list of annotation strings, never null
     */
    public List<String> getAnnotations() {
        return annotations;
    }

    /**
     * Returns the superclass name.
     *
     * @return the superclass name, or null if none (Object is implicit)
     */
    public String getSuperClass() {
        return superClass;
    }

    /**
     * Returns the implemented interfaces.
     *
     * @return immutable list of interface names, never null
     */
    public List<String> getInterfaces() {
        return interfaces;
    }

    /**
     * Returns the type parameters for generic classes.
     *
     * @return immutable list of type parameter strings, never null
     */
    public List<String> getTypeParameters() {
        return typeParameters;
    }

    /**
     * Returns the fields declared in this class.
     *
     * @return immutable list of fields, never null
     */
    public List<FieldInfo> getFields() {
        return fields;
    }

    /**
     * Returns the methods declared in this class (excluding constructors).
     *
     * @return immutable list of methods, never null
     */
    public List<MethodInfo> getMethods() {
        return methods;
    }

    /**
     * Returns the constructors declared in this class.
     *
     * @return immutable list of constructors, never null
     */
    public List<MethodInfo> getConstructors() {
        return constructors;
    }

    /**
     * Returns the inner classes declared in this class.
     *
     * @return immutable list of inner classes, never null
     */
    public List<ClassInfo> getInnerClasses() {
        return innerClasses;
    }

    /**
     * Returns the original JavaDoc comment.
     *
     * @return the JavaDoc comment, or null if not present
     */
    public String getJavadoc() {
        return javadoc;
    }

    /**
     * Returns the AI-generated class summary.
     *
     * @return the generated summary, or null if not generated
     */
    public String getGeneratedSummary() {
        return generatedSummary;
    }

    /**
     * Returns the full source code of this class.
     *
     * @return the source code, or null if not available
     */
    public String getSourceCode() {
        return sourceCode;
    }

    /**
     * Returns the source location where this class is defined.
     *
     * @return the source location, or null if not available
     */
    public SourceLocation getSourceLocation() {
        return sourceLocation;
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
     * This list is pre-computed and cached for efficiency.
     *
     * @return immutable list of all methods and constructors
     */
    public List<MethodInfo> getAllMethods() {
        return allMethods;
    }

    /**
     * Equality based on qualified name only.
     */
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
     *
     * <p>Required fields: {@code name}, {@code qualifiedName}, {@code classType}.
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
        private SourceLocation sourceLocation;

        private Builder() {
        }

        /**
         * Sets the simple class name (required).
         *
         * @param name the class name
         * @return this builder
         * @throws IllegalArgumentException if name is null or blank
         */
        public Builder name(String name) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("name must not be null or blank");
            }
            this.name = name;
            return this;
        }

        /**
         * Sets the fully qualified class name (required).
         *
         * @param qualifiedName the qualified name
         * @return this builder
         * @throws IllegalArgumentException if qualifiedName is null or blank
         */
        public Builder qualifiedName(String qualifiedName) {
            if (qualifiedName == null || qualifiedName.isBlank()) {
                throw new IllegalArgumentException("qualifiedName must not be null or blank");
            }
            this.qualifiedName = qualifiedName;
            return this;
        }

        /**
         * Sets the package name.
         *
         * @param packageName the package name, may be null for default package
         * @return this builder
         */
        public Builder packageName(String packageName) {
            this.packageName = packageName;
            return this;
        }

        /**
         * Sets the class type (required).
         *
         * @param classType the class type
         * @return this builder
         * @throws IllegalArgumentException if classType is null
         */
        public Builder classType(ClassType classType) {
            if (classType == null) {
                throw new IllegalArgumentException("classType must not be null");
            }
            this.classType = classType;
            return this;
        }

        /**
         * Sets the class modifiers.
         *
         * @param modifiers the modifiers, may be null for empty set
         * @return this builder
         */
        public Builder modifiers(Set<Modifier> modifiers) {
            this.modifiers = modifiers;
            return this;
        }

        /**
         * Sets the class annotations.
         *
         * @param annotations the annotations, may be null for empty list
         * @return this builder
         */
        public Builder annotations(List<String> annotations) {
            this.annotations = annotations;
            return this;
        }

        /**
         * Sets the superclass name.
         *
         * @param superClass the superclass name
         * @return this builder
         */
        public Builder superClass(String superClass) {
            this.superClass = superClass;
            return this;
        }

        /**
         * Sets the implemented interfaces.
         *
         * @param interfaces the interface names, may be null for empty list
         * @return this builder
         */
        public Builder interfaces(List<String> interfaces) {
            this.interfaces = interfaces;
            return this;
        }

        /**
         * Sets the type parameters.
         *
         * @param typeParameters the type parameters, may be null for empty list
         * @return this builder
         */
        public Builder typeParameters(List<String> typeParameters) {
            this.typeParameters = typeParameters;
            return this;
        }

        /**
         * Sets the fields.
         *
         * @param fields the fields, may be null for empty list
         * @return this builder
         */
        public Builder fields(List<FieldInfo> fields) {
            this.fields = fields;
            return this;
        }

        /**
         * Sets the methods (excluding constructors).
         *
         * @param methods the methods, may be null for empty list
         * @return this builder
         */
        public Builder methods(List<MethodInfo> methods) {
            this.methods = methods;
            return this;
        }

        /**
         * Sets the constructors.
         *
         * @param constructors the constructors, may be null for empty list
         * @return this builder
         */
        public Builder constructors(List<MethodInfo> constructors) {
            this.constructors = constructors;
            return this;
        }

        /**
         * Sets the inner classes.
         *
         * @param innerClasses the inner classes, may be null for empty list
         * @return this builder
         */
        public Builder innerClasses(List<ClassInfo> innerClasses) {
            this.innerClasses = innerClasses;
            return this;
        }

        /**
         * Sets the JavaDoc comment.
         *
         * @param javadoc the JavaDoc
         * @return this builder
         */
        public Builder javadoc(String javadoc) {
            this.javadoc = javadoc;
            return this;
        }

        /**
         * Sets the AI-generated summary.
         *
         * @param generatedSummary the generated summary
         * @return this builder
         */
        public Builder generatedSummary(String generatedSummary) {
            this.generatedSummary = generatedSummary;
            return this;
        }

        /**
         * Sets the source code.
         *
         * @param sourceCode the source code
         * @return this builder
         */
        public Builder sourceCode(String sourceCode) {
            this.sourceCode = sourceCode;
            return this;
        }

        /**
         * Sets the source location.
         *
         * @param sourceLocation the source location
         * @return this builder
         */
        public Builder sourceLocation(SourceLocation sourceLocation) {
            this.sourceLocation = sourceLocation;
            return this;
        }

        /**
         * Builds the ClassInfo instance.
         *
         * @return the built ClassInfo
         * @throws NullPointerException if required fields are not set
         */
        public ClassInfo build() {
            return new ClassInfo(this);
        }
    }
}
