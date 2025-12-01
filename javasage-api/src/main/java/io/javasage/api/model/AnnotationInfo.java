package io.javasage.api.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Information about a Java annotation.
 *
 * <p>This is an immutable value object representing an annotation
 * on a class, method, field, or parameter.
 *
 * @since 1.0.0
 */
public final class AnnotationInfo {

    private final String name;
    private final String qualifiedName;
    private final Map<String, Object> attributes;
    private final List<AnnotationInfo> nestedAnnotations;

    private AnnotationInfo(Builder builder) {
        this.name = Objects.requireNonNull(builder.name, "name must not be null");
        this.qualifiedName = builder.qualifiedName != null ? builder.qualifiedName : builder.name;
        this.attributes = builder.attributes != null ? Map.copyOf(builder.attributes) : Map.of();
        this.nestedAnnotations = builder.nestedAnnotations != null
                ? List.copyOf(builder.nestedAnnotations) : List.of();
    }

    /**
     * Creates a new builder for AnnotationInfo.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates an AnnotationInfo with just a name.
     *
     * @param name the annotation name
     * @return a new AnnotationInfo
     */
    public static AnnotationInfo of(String name) {
        return builder().name(name).build();
    }

    public String getName() {
        return name;
    }

    public String getQualifiedName() {
        return qualifiedName;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public List<AnnotationInfo> getNestedAnnotations() {
        return nestedAnnotations;
    }

    /**
     * Gets an attribute value by name.
     *
     * @param attributeName the attribute name
     * @return the attribute value, or null if not present
     */
    public Object getAttribute(String attributeName) {
        return attributes.get(attributeName);
    }

    /**
     * Checks if this annotation has any attributes.
     *
     * @return true if attributes are present
     */
    public boolean hasAttributes() {
        return !attributes.isEmpty();
    }

    /**
     * Returns the annotation as it would appear in source code.
     *
     * @return formatted annotation string
     */
    public String toSourceString() {
        StringBuilder sb = new StringBuilder("@");
        sb.append(name);

        if (!attributes.isEmpty()) {
            sb.append("(");
            boolean first = true;
            for (Map.Entry<String, Object> entry : attributes.entrySet()) {
                if (!first) {
                    sb.append(", ");
                }
                first = false;

                // Single "value" attribute can omit the name
                if (attributes.size() == 1 && "value".equals(entry.getKey())) {
                    sb.append(formatValue(entry.getValue()));
                } else {
                    sb.append(entry.getKey()).append(" = ").append(formatValue(entry.getValue()));
                }
            }
            sb.append(")");
        }

        return sb.toString();
    }

    private String formatValue(Object value) {
        if (value instanceof String) {
            return "\"" + value + "\"";
        } else if (value instanceof Class<?>) {
            return ((Class<?>) value).getSimpleName() + ".class";
        } else if (value.getClass().isArray()) {
            return "{...}";
        }
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AnnotationInfo that = (AnnotationInfo) o;
        return Objects.equals(qualifiedName, that.qualifiedName) &&
                Objects.equals(attributes, that.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(qualifiedName, attributes);
    }

    @Override
    public String toString() {
        return toSourceString();
    }

    /**
     * Builder for creating AnnotationInfo instances.
     */
    public static final class Builder {
        private String name;
        private String qualifiedName;
        private Map<String, Object> attributes;
        private List<AnnotationInfo> nestedAnnotations;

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

        public Builder attributes(Map<String, Object> attributes) {
            this.attributes = attributes;
            return this;
        }

        public Builder nestedAnnotations(List<AnnotationInfo> nestedAnnotations) {
            this.nestedAnnotations = nestedAnnotations;
            return this;
        }

        public AnnotationInfo build() {
            return new AnnotationInfo(this);
        }
    }
}
