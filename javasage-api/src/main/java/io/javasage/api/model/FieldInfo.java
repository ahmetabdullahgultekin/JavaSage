package io.javasage.api.model;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Information about a field in a Java class.
 *
 * <p>This is an immutable value object representing a field declaration.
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

    private FieldInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.type = Objects.requireNonNull(builder.type, "type must not be null");
        this.modifiers = builder.modifiers != null ? Set.copyOf(builder.modifiers) : Set.of();
        this.annotations = builder.annotations != null ? List.copyOf(builder.annotations) : List.of();
        this.initializer = builder.initializer;
        this.javadoc = builder.javadoc;
    }

    /**
     * Creates a new builder for FieldInfo.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public Set<Modifier> getModifiers() {
        return modifiers;
    }

    public List<String> getAnnotations() {
        return annotations;
    }

    public String getInitializer() {
        return initializer;
    }

    public String getJavadoc() {
        return javadoc;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FieldInfo fieldInfo = (FieldInfo) o;
        return Objects.equals(name, fieldInfo.name) &&
                Objects.equals(type, fieldInfo.type) &&
                Objects.equals(modifiers, fieldInfo.modifiers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type, modifiers);
    }

    @Override
    public String toString() {
        return String.format("%s %s %s", modifiers, type, name);
    }

    /**
     * Builder for creating FieldInfo instances.
     */
    public static final class Builder {
        private String name;
        private String type;
        private Set<Modifier> modifiers;
        private List<String> annotations;
        private String initializer;
        private String javadoc;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder type(String type) {
            this.type = type;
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

        public Builder initializer(String initializer) {
            this.initializer = initializer;
            return this;
        }

        public Builder javadoc(String javadoc) {
            this.javadoc = javadoc;
            return this;
        }

        public FieldInfo build() {
            return new FieldInfo(this);
        }
    }
}
