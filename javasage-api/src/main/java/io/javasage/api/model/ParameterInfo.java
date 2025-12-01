package io.javasage.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Information about a method or constructor parameter.
 *
 * <p>This is an immutable value object representing a parameter
 * in a method or constructor signature. Use {@link #builder()} to create
 * new instances or {@link #toBuilder()} to create modified copies.
 *
 * <p>For simple cases, convenience factory methods {@link #of(String, String)}
 * and {@link #of(String, String, boolean)} are provided.
 *
 * @since 1.0.0
 */
public final class ParameterInfo {

    private final String name;
    private final String type;
    private final List<String> annotations;
    private final boolean varArgs;

    private ParameterInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.type = Objects.requireNonNull(builder.type, "type must not be null");
        this.annotations = builder.annotations != null ? List.copyOf(builder.annotations) : List.of();
        this.varArgs = builder.varArgs;
    }

    /**
     * Creates a new builder for ParameterInfo.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a simple parameter without annotations or varargs.
     * Convenience factory method for common case.
     *
     * @param name the parameter name
     * @param type the parameter type
     * @return a new ParameterInfo instance
     * @throws IllegalArgumentException if name or type is null or blank
     */
    public static ParameterInfo of(String name, String type) {
        return builder().name(name).type(type).build();
    }

    /**
     * Creates a parameter with varargs flag but no annotations.
     *
     * @param name    the parameter name
     * @param type    the parameter type
     * @param varArgs true if this is a varargs parameter
     * @return a new ParameterInfo instance
     * @throws IllegalArgumentException if name or type is null or blank
     */
    public static ParameterInfo of(String name, String type, boolean varArgs) {
        return builder().name(name).type(type).varArgs(varArgs).build();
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
                .type(this.type)
                .annotations(this.annotations.isEmpty() ? null : new ArrayList<>(this.annotations))
                .varArgs(this.varArgs);
    }

    /**
     * Returns the parameter name.
     *
     * @return the parameter name, never null
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the parameter type.
     *
     * @return the parameter type, never null
     */
    public String getType() {
        return type;
    }

    /**
     * Returns the annotations on this parameter.
     *
     * @return immutable list of annotation strings, never null
     */
    public List<String> getAnnotations() {
        return annotations;
    }

    /**
     * Returns whether this is a varargs parameter.
     *
     * @return true if this is a varargs parameter
     */
    public boolean isVarArgs() {
        return varArgs;
    }

    /**
     * Returns the parameter as it would appear in source code.
     *
     * @return formatted parameter string
     */
    public String toSourceString() {
        StringBuilder sb = new StringBuilder();
        for (String annotation : annotations) {
            sb.append(annotation).append(" ");
        }
        sb.append(type);
        if (varArgs) {
            sb.append("...");
        }
        sb.append(" ").append(name);
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParameterInfo that = (ParameterInfo) o;
        return varArgs == that.varArgs &&
                Objects.equals(name, that.name) &&
                Objects.equals(type, that.type) &&
                Objects.equals(annotations, that.annotations);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type, annotations, varArgs);
    }

    @Override
    public String toString() {
        return toSourceString();
    }

    /**
     * Builder for creating ParameterInfo instances.
     *
     * <p>Required fields: {@code name} and {@code type}.
     */
    public static final class Builder {
        private String name;
        private String type;
        private List<String> annotations;
        private boolean varArgs;

        private Builder() {
        }

        /**
         * Sets the parameter name (required).
         *
         * @param name the parameter name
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
         * Sets the parameter type (required).
         *
         * @param type the parameter type
         * @return this builder
         * @throws IllegalArgumentException if type is null or blank
         */
        public Builder type(String type) {
            if (type == null || type.isBlank()) {
                throw new IllegalArgumentException("type must not be null or blank");
            }
            this.type = type;
            return this;
        }

        /**
         * Sets the parameter annotations.
         *
         * @param annotations the annotations, may be null for empty list
         * @return this builder
         */
        public Builder annotations(List<String> annotations) {
            this.annotations = annotations;
            return this;
        }

        /**
         * Sets whether this is a varargs parameter.
         *
         * @param varArgs true if this is a varargs parameter
         * @return this builder
         */
        public Builder varArgs(boolean varArgs) {
            this.varArgs = varArgs;
            return this;
        }

        /**
         * Builds the ParameterInfo instance.
         *
         * @return the built ParameterInfo
         * @throws NullPointerException if required fields are not set
         */
        public ParameterInfo build() {
            return new ParameterInfo(this);
        }
    }
}
