package io.javasage.api.model;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Information about a method in a Java class.
 *
 * <p>This is an immutable value object representing a method declaration.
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
    }

    /**
     * Creates a new builder for MethodInfo.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public String getReturnType() {
        return returnType;
    }

    public List<ParameterInfo> getParameters() {
        return parameters;
    }

    public Set<Modifier> getModifiers() {
        return modifiers;
    }

    public List<String> getAnnotations() {
        return annotations;
    }

    public List<String> getThrownExceptions() {
        return thrownExceptions;
    }

    public List<String> getTypeParameters() {
        return typeParameters;
    }

    public String getBody() {
        return body;
    }

    public String getJavadoc() {
        return javadoc;
    }

    public String getGeneratedComment() {
        return generatedComment;
    }

    public boolean isConstructor() {
        return constructor;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MethodInfo that = (MethodInfo) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(parameters, that.parameters);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, parameters);
    }

    @Override
    public String toString() {
        return getSignature();
    }

    /**
     * Builder for creating MethodInfo instances.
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

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder returnType(String returnType) {
            this.returnType = returnType;
            return this;
        }

        public Builder parameters(List<ParameterInfo> parameters) {
            this.parameters = parameters;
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

        public Builder thrownExceptions(List<String> thrownExceptions) {
            this.thrownExceptions = thrownExceptions;
            return this;
        }

        public Builder typeParameters(List<String> typeParameters) {
            this.typeParameters = typeParameters;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder javadoc(String javadoc) {
            this.javadoc = javadoc;
            return this;
        }

        public Builder generatedComment(String generatedComment) {
            this.generatedComment = generatedComment;
            return this;
        }

        public Builder constructor(boolean constructor) {
            this.constructor = constructor;
            return this;
        }

        public MethodInfo build() {
            return new MethodInfo(this);
        }
    }
}
