package io.javasage.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Information about a method in a Java class.
 *
 * <p>This is an immutable value object representing a method declaration.
 * Use {@link #builder()} to create new instances or {@link #toBuilder()}
 * to create a modified copy.
 *
 * <p>Equality is based on method signature: name, return type, parameters,
 * and whether it's a constructor. This correctly handles method overloading.
 *
 * @since 1.0.0
 */
public final class MethodInfo {

    private final String name;
    private final String returnType;
    private final List<ParameterInfo> parameters;
    private final Set<Modifier> modifiers;
    private final List<String> annotations;
    private final List<String> thrownExceptions;
    private final List<String> typeParameters;
    private final String body;
    private final String javadoc;
    private final String generatedComment;
    private final boolean constructor;
    private final SourceLocation sourceLocation;

    private MethodInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.returnType = builder.returnType;
        this.parameters = builder.parameters != null ? List.copyOf(builder.parameters) : List.of();
        this.modifiers = builder.modifiers != null ? Set.copyOf(builder.modifiers) : Set.of();
        this.annotations = builder.annotations != null ? List.copyOf(builder.annotations) : List.of();
        this.thrownExceptions = builder.thrownExceptions != null ? List.copyOf(builder.thrownExceptions) : List.of();
        this.typeParameters = builder.typeParameters != null ? List.copyOf(builder.typeParameters) : List.of();
        this.body = builder.body;
        this.javadoc = builder.javadoc;
        this.generatedComment = builder.generatedComment;
        this.constructor = builder.constructor;
        this.sourceLocation = builder.sourceLocation;
    }

    /**
     * Creates a new builder for MethodInfo.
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
                .returnType(this.returnType)
                .parameters(new ArrayList<>(this.parameters))
                .modifiers(this.modifiers.isEmpty() ? null : Set.copyOf(this.modifiers))
                .annotations(this.annotations.isEmpty() ? null : new ArrayList<>(this.annotations))
                .thrownExceptions(this.thrownExceptions.isEmpty() ? null : new ArrayList<>(this.thrownExceptions))
                .typeParameters(this.typeParameters.isEmpty() ? null : new ArrayList<>(this.typeParameters))
                .body(this.body)
                .javadoc(this.javadoc)
                .generatedComment(this.generatedComment)
                .constructor(this.constructor)
                .sourceLocation(this.sourceLocation);
    }

    /**
     * Returns the method name.
     *
     * @return the method name, never null
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the return type of the method.
     *
     * @return the return type, or null for constructors
     */
    public String getReturnType() {
        return returnType;
    }

    /**
     * Returns the method parameters.
     *
     * @return immutable list of parameters, never null
     */
    public List<ParameterInfo> getParameters() {
        return parameters;
    }

    /**
     * Returns the method modifiers.
     *
     * @return immutable set of modifiers, never null
     */
    public Set<Modifier> getModifiers() {
        return modifiers;
    }

    /**
     * Returns the annotations on this method.
     *
     * @return immutable list of annotation strings, never null
     */
    public List<String> getAnnotations() {
        return annotations;
    }

    /**
     * Returns the exceptions declared in the throws clause.
     *
     * @return immutable list of exception type names, never null
     */
    public List<String> getThrownExceptions() {
        return thrownExceptions;
    }

    /**
     * Returns the type parameters for generic methods.
     *
     * @return immutable list of type parameter strings, never null
     */
    public List<String> getTypeParameters() {
        return typeParameters;
    }

    /**
     * Returns the method body source code.
     *
     * @return the method body, or null if not available
     */
    public String getBody() {
        return body;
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
     * Returns the AI-generated comment.
     *
     * @return the generated comment, or null if not generated
     */
    public String getGeneratedComment() {
        return generatedComment;
    }

    /**
     * Returns whether this represents a constructor.
     *
     * @return true if this is a constructor, false for regular methods
     */
    public boolean isConstructor() {
        return constructor;
    }

    /**
     * Returns the source location where this method is defined.
     *
     * @return the source location, or null if not available
     */
    public SourceLocation getSourceLocation() {
        return sourceLocation;
    }

    public boolean isPublic() {
        return modifiers.contains(Modifier.PUBLIC);
    }

    public boolean isPrivate() {
        return modifiers.contains(Modifier.PRIVATE);
    }

    public boolean isProtected() {
        return modifiers.contains(Modifier.PROTECTED);
    }

    public boolean isStatic() {
        return modifiers.contains(Modifier.STATIC);
    }

    public boolean isAbstract() {
        return modifiers.contains(Modifier.ABSTRACT);
    }

    public boolean isFinal() {
        return modifiers.contains(Modifier.FINAL);
    }

    /**
     * Returns the method signature as it would appear in source code.
     *
     * @return the method signature
     */
    public String getSignature() {
        StringBuilder sb = new StringBuilder();

        // Modifiers
        String modifierStr = modifiers.stream()
                .map(Modifier::getKeyword)
                .collect(Collectors.joining(" "));
        if (!modifierStr.isEmpty()) {
            sb.append(modifierStr).append(" ");
        }

        // Type parameters
        if (!typeParameters.isEmpty()) {
            sb.append("<").append(String.join(", ", typeParameters)).append("> ");
        }

        // Return type (not for constructors)
        if (!constructor && returnType != null) {
            sb.append(returnType).append(" ");
        }

        // Name
        sb.append(name);

        // Parameters
        sb.append("(");
        sb.append(parameters.stream()
                .map(ParameterInfo::toSourceString)
                .collect(Collectors.joining(", ")));
        sb.append(")");

        // Exceptions
        if (!thrownExceptions.isEmpty()) {
            sb.append(" throws ").append(String.join(", ", thrownExceptions));
        }

        return sb.toString();
    }

    /**
     * Returns the parameters as a comma-separated string of "type name" pairs.
     *
     * @return parameters string
     */
    public String getParametersAsString() {
        return parameters.stream()
                .map(p -> p.getType() + " " + p.getName())
                .collect(Collectors.joining(", "));
    }

    /**
     * Equality based on method signature: name, return type, parameters, and constructor flag.
     * This correctly handles method overloading scenarios.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MethodInfo that = (MethodInfo) o;
        return constructor == that.constructor &&
                Objects.equals(name, that.name) &&
                Objects.equals(returnType, that.returnType) &&
                Objects.equals(parameters, that.parameters);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, returnType, parameters, constructor);
    }

    @Override
    public String toString() {
        return getSignature();
    }

    /**
     * Builder for creating MethodInfo instances.
     *
     * <p>Required field: {@code name}. All other fields are optional.
     */
    public static final class Builder {
        private String name;
        private String returnType;
        private List<ParameterInfo> parameters;
        private Set<Modifier> modifiers;
        private List<String> annotations;
        private List<String> thrownExceptions;
        private List<String> typeParameters;
        private String body;
        private String javadoc;
        private String generatedComment;
        private boolean constructor;
        private SourceLocation sourceLocation;

        private Builder() {
        }

        /**
         * Sets the method name (required).
         *
         * @param name the method name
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
         * Sets the return type.
         *
         * @param returnType the return type, null for constructors or void
         * @return this builder
         */
        public Builder returnType(String returnType) {
            this.returnType = returnType;
            return this;
        }

        /**
         * Sets the method parameters.
         *
         * @param parameters the parameters, may be null for empty list
         * @return this builder
         */
        public Builder parameters(List<ParameterInfo> parameters) {
            this.parameters = parameters;
            return this;
        }

        /**
         * Sets the method modifiers.
         *
         * @param modifiers the modifiers, may be null for empty set
         * @return this builder
         */
        public Builder modifiers(Set<Modifier> modifiers) {
            this.modifiers = modifiers;
            return this;
        }

        /**
         * Sets the method annotations.
         *
         * @param annotations the annotations, may be null for empty list
         * @return this builder
         */
        public Builder annotations(List<String> annotations) {
            this.annotations = annotations;
            return this;
        }

        /**
         * Sets the thrown exceptions.
         *
         * @param thrownExceptions the exception type names, may be null
         * @return this builder
         */
        public Builder thrownExceptions(List<String> thrownExceptions) {
            this.thrownExceptions = thrownExceptions;
            return this;
        }

        /**
         * Sets the type parameters for generic methods.
         *
         * @param typeParameters the type parameters, may be null
         * @return this builder
         */
        public Builder typeParameters(List<String> typeParameters) {
            this.typeParameters = typeParameters;
            return this;
        }

        /**
         * Sets the method body source code.
         *
         * @param body the method body
         * @return this builder
         */
        public Builder body(String body) {
            this.body = body;
            return this;
        }

        /**
         * Sets the original JavaDoc comment.
         *
         * @param javadoc the JavaDoc comment
         * @return this builder
         */
        public Builder javadoc(String javadoc) {
            this.javadoc = javadoc;
            return this;
        }

        /**
         * Sets the AI-generated comment.
         *
         * @param generatedComment the generated comment
         * @return this builder
         */
        public Builder generatedComment(String generatedComment) {
            this.generatedComment = generatedComment;
            return this;
        }

        /**
         * Sets whether this is a constructor.
         *
         * @param constructor true if this is a constructor
         * @return this builder
         */
        public Builder constructor(boolean constructor) {
            this.constructor = constructor;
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
         * Builds the MethodInfo instance.
         *
         * @return the built MethodInfo
         * @throws NullPointerException if required field name is not set
         */
        public MethodInfo build() {
            return new MethodInfo(this);
        }
    }
}
