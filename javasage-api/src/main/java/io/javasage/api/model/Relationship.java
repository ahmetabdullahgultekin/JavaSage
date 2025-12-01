package io.javasage.api.model;

import java.util.Objects;

/**
 * Represents a relationship between two code elements.
 *
 * <p>This immutable value object models relationships for UML diagrams,
 * including inheritance, implementation, dependencies, and associations.
 *
 * @since 1.0.0
 */
public final class Relationship {

    private final String sourceClass;
    private final String targetClass;
    private final RelationshipType type;
    private final String label;
    private final Cardinality sourceCardinality;
    private final Cardinality targetCardinality;

    private Relationship(Builder builder) {
        this.sourceClass = Objects.requireNonNull(builder.sourceClass, "sourceClass must not be null");
        this.targetClass = Objects.requireNonNull(builder.targetClass, "targetClass must not be null");
        this.type = Objects.requireNonNull(builder.type, "type must not be null");
        this.label = builder.label;
        this.sourceCardinality = builder.sourceCardinality;
        this.targetCardinality = builder.targetCardinality;
    }

    /**
     * Creates a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates an inheritance (extends) relationship.
     *
     * @param subClass   the subclass name
     * @param superClass the superclass name
     * @return the relationship
     */
    public static Relationship inheritance(String subClass, String superClass) {
        return builder()
                .sourceClass(subClass)
                .targetClass(superClass)
                .type(RelationshipType.INHERITANCE)
                .build();
    }

    /**
     * Creates an implementation (implements) relationship.
     *
     * @param implementor the implementing class name
     * @param interfaceName the interface name
     * @return the relationship
     */
    public static Relationship implementation(String implementor, String interfaceName) {
        return builder()
                .sourceClass(implementor)
                .targetClass(interfaceName)
                .type(RelationshipType.IMPLEMENTATION)
                .build();
    }

    /**
     * Creates a dependency (uses) relationship.
     *
     * @param dependent the dependent class name
     * @param dependency the dependency class name
     * @return the relationship
     */
    public static Relationship dependency(String dependent, String dependency) {
        return builder()
                .sourceClass(dependent)
                .targetClass(dependency)
                .type(RelationshipType.DEPENDENCY)
                .build();
    }

    /**
     * Creates an association (has-a) relationship.
     *
     * @param owner the owning class name
     * @param associated the associated class name
     * @return the relationship
     */
    public static Relationship association(String owner, String associated) {
        return builder()
                .sourceClass(owner)
                .targetClass(associated)
                .type(RelationshipType.ASSOCIATION)
                .build();
    }

    /**
     * Creates a builder pre-populated with this instance's values.
     *
     * @return a new builder
     */
    public Builder toBuilder() {
        return new Builder()
                .sourceClass(this.sourceClass)
                .targetClass(this.targetClass)
                .type(this.type)
                .label(this.label)
                .sourceCardinality(this.sourceCardinality)
                .targetCardinality(this.targetCardinality);
    }

    /**
     * Returns the source class of the relationship.
     *
     * @return the source class name, never null
     */
    public String getSourceClass() {
        return sourceClass;
    }

    /**
     * Returns the target class of the relationship.
     *
     * @return the target class name, never null
     */
    public String getTargetClass() {
        return targetClass;
    }

    /**
     * Returns the type of relationship.
     *
     * @return the relationship type, never null
     */
    public RelationshipType getType() {
        return type;
    }

    /**
     * Returns the optional label for the relationship.
     *
     * @return the label, or null if not set
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns the cardinality at the source end.
     *
     * @return the source cardinality, or null if not applicable
     */
    public Cardinality getSourceCardinality() {
        return sourceCardinality;
    }

    /**
     * Returns the cardinality at the target end.
     *
     * @return the target cardinality, or null if not applicable
     */
    public Cardinality getTargetCardinality() {
        return targetCardinality;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Relationship that = (Relationship) o;
        return Objects.equals(sourceClass, that.sourceClass) &&
                Objects.equals(targetClass, that.targetClass) &&
                type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceClass, targetClass, type);
    }

    @Override
    public String toString() {
        return String.format("%s -[%s]-> %s", sourceClass, type.getSymbol(), targetClass);
    }

    /**
     * Types of relationships between classes.
     */
    public enum RelationshipType {
        /**
         * Inheritance (extends) - solid line with hollow triangle.
         */
        INHERITANCE("--|>", "extends"),

        /**
         * Implementation (implements) - dashed line with hollow triangle.
         */
        IMPLEMENTATION("..|>", "implements"),

        /**
         * Dependency (uses) - dashed line with arrow.
         */
        DEPENDENCY("..>", "uses"),

        /**
         * Association (has-a) - solid line with arrow.
         */
        ASSOCIATION("-->", "has"),

        /**
         * Aggregation (has-a, shared) - solid line with hollow diamond.
         */
        AGGREGATION("o--", "aggregates"),

        /**
         * Composition (has-a, owned) - solid line with filled diamond.
         */
        COMPOSITION("*--", "composes");

        private final String symbol;
        private final String description;

        RelationshipType(String symbol, String description) {
            this.symbol = symbol;
            this.description = description;
        }

        /**
         * Returns the UML symbol for this relationship.
         *
         * @return the symbol
         */
        public String getSymbol() {
            return symbol;
        }

        /**
         * Returns a description of this relationship.
         *
         * @return the description
         */
        public String getDescription() {
            return description;
        }
    }

    /**
     * Cardinality indicators for relationships.
     */
    public enum Cardinality {
        ONE("1"),
        ZERO_OR_ONE("0..1"),
        ZERO_OR_MANY("0..*"),
        ONE_OR_MANY("1..*"),
        MANY("*");

        private final String notation;

        Cardinality(String notation) {
            this.notation = notation;
        }

        /**
         * Returns the UML notation for this cardinality.
         *
         * @return the notation
         */
        public String getNotation() {
            return notation;
        }

        @Override
        public String toString() {
            return notation;
        }
    }

    /**
     * Builder for creating Relationship instances.
     *
     * <p>Required fields: {@code sourceClass}, {@code targetClass}, {@code type}.
     */
    public static final class Builder {
        private String sourceClass;
        private String targetClass;
        private RelationshipType type;
        private String label;
        private Cardinality sourceCardinality;
        private Cardinality targetCardinality;

        private Builder() {
        }

        /**
         * Sets the source class name (required).
         *
         * @param sourceClass the source class name
         * @return this builder
         * @throws IllegalArgumentException if sourceClass is null or blank
         */
        public Builder sourceClass(String sourceClass) {
            if (sourceClass == null || sourceClass.isBlank()) {
                throw new IllegalArgumentException("sourceClass must not be null or blank");
            }
            this.sourceClass = sourceClass;
            return this;
        }

        /**
         * Sets the target class name (required).
         *
         * @param targetClass the target class name
         * @return this builder
         * @throws IllegalArgumentException if targetClass is null or blank
         */
        public Builder targetClass(String targetClass) {
            if (targetClass == null || targetClass.isBlank()) {
                throw new IllegalArgumentException("targetClass must not be null or blank");
            }
            this.targetClass = targetClass;
            return this;
        }

        /**
         * Sets the relationship type (required).
         *
         * @param type the relationship type
         * @return this builder
         * @throws NullPointerException if type is null
         */
        public Builder type(RelationshipType type) {
            this.type = Objects.requireNonNull(type, "type must not be null");
            return this;
        }

        /**
         * Sets an optional label for the relationship.
         *
         * @param label the relationship label, may be null
         * @return this builder
         */
        public Builder label(String label) {
            this.label = label;
            return this;
        }

        /**
         * Sets the cardinality at the source end.
         *
         * @param cardinality the source cardinality, may be null
         * @return this builder
         */
        public Builder sourceCardinality(Cardinality cardinality) {
            this.sourceCardinality = cardinality;
            return this;
        }

        /**
         * Sets the cardinality at the target end.
         *
         * @param cardinality the target cardinality, may be null
         * @return this builder
         */
        public Builder targetCardinality(Cardinality cardinality) {
            this.targetCardinality = cardinality;
            return this;
        }

        /**
         * Builds the Relationship instance.
         *
         * @return the built Relationship
         * @throws NullPointerException if required fields are not set
         */
        public Relationship build() {
            return new Relationship(this);
        }
    }
}
