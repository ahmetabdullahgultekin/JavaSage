package io.javasage.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Information about a field in a Java class.
 *
 * <p>This is an immutable value object representing a field declaration.
 * Use {@link #builder()} to create new instances or {@link #toBuilder()}
 * to create modified copies.
 *
 * <p>Equality is based on field identity: name and type only.
 * Modifiers and annotations are not considered for equality.
 *
 * @since 1.0.0
 */
public final class FieldInfo {

    private final String name;
    private final String type;
    private final Set<Modifier> modifiers;
    private final List<String> annotations;
    private final String initializer;
    private final String javadoc;
    private final SourceLocation sourceLocation;

    private FieldInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.type = Objects.requireNonNull(builder.type, "type must not be null");
        this.modifiers = builder.modifiers != null ? Set.copyOf(builder.modifiers) : Set.of();
        this.annotations = builder.annotations != null ? List.copyOf(builder.annotations) : List.of();
        this.initializer = builder.initializer;
        this.javadoc = builder.javadoc;
        this.sourceLocation = builder.sourceLocation;
    }

    /**
     * Creates a new builder for FieldInfo.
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
                .type(this.type)
                .modifiers(this.modifiers.isEmpty() ? null : Set.copyOf(this.modifiers))
                .annotations(this.annotations.isEmpty() ? null : new ArrayList<>(this.annotations))
                .initializer(this.initializer)
                .javadoc(this.javadoc)
                .sourceLocation(this.sourceLocation);
    }

    /**
     * Returns the field name.
     *
     * @return the field name, never null
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the field type.
     *
     * @return the field type, never null
     */
    public String getType() {
        return type;
    }

    /**
     * Returns the field modifiers.
     *
     * @return immutable set of modifiers, never null
     */
    public Set<Modifier> getModifiers() {
        return modifiers;
    }

    /**
     * Returns the annotations on this field.
     *
     * @return immutable list of annotation strings, never null
     */
    public List<String> getAnnotations() {
        return annotations;
    }

    /**
     * Returns the field initializer expression.
     *
     * @return the initializer, or null if not initialized
     */
    public String getInitializer() {
        return initializer;
    }

    /**
     * Returns the JavaDoc comment for this field.
     *
     * @return the JavaDoc, or null if not present
     */
    public String getJavadoc() {
        return javadoc;
    }

    /**
     * Returns the source location where this field is defined.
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

    public boolean isFinal() {
        return modifiers.contains(Modifier.FINAL);
    }

    /**
     * Equality based on field identity: name and type only.
     * Modifiers and annotations are not considered.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FieldInfo fieldInfo = (FieldInfo) o;
        return Objects.equals(name, fieldInfo.name) &&
                Objects.equals(type, fieldInfo.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (!modifiers.isEmpty()) {
            modifiers.forEach(m -> sb.append(m.getKeyword()).append(" "));
        }
        sb.append(type).append(" ").append(name);
        return sb.toString();
    }

    /**
     * Builder for creating FieldInfo instances.
     *
     * <p>Required fields: {@code name} and {@code type}.
     */
    public static final class Builder {
        private String name;
        private String type;
        private Set<Modifier> modifiers;
        private List<String> annotations;
        private String initializer;
        private String javadoc;
        private SourceLocation sourceLocation;

        private Builder() {
        }

        /**
         * Sets the field name (required).
         *
         * @param name the field name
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
         * Sets the field type (required).
         *
         * @param type the field type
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
         * Sets the field modifiers.
         *
         * @param modifiers the modifiers, may be null for empty set
         * @return this builder
         */
        public Builder modifiers(Set<Modifier> modifiers) {
            this.modifiers = modifiers;
            return this;
        }

        /**
         * Sets the field annotations.
         *
         * @param annotations the annotations, may be null for empty list
         * @return this builder
         */
        public Builder annotations(List<String> annotations) {
            this.annotations = annotations;
            return this;
        }

        /**
         * Sets the field initializer expression.
         *
         * @param initializer the initializer
         * @return this builder
         */
        public Builder initializer(String initializer) {
            this.initializer = initializer;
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
         * Builds the FieldInfo instance.
         *
         * @return the built FieldInfo
         * @throws NullPointerException if required fields are not set
         */
        public FieldInfo build() {
            return new FieldInfo(this);
        }
    }
}
