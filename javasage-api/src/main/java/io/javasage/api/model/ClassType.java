package io.javasage.api.model;

import java.util.Optional;

/**
 * Types of Java type declarations.
 *
 * @since 1.0.0
 */
public enum ClassType {

    /**
     * A regular Java class.
     */
    CLASS("class"),

    /**
     * A Java interface.
     */
    INTERFACE("interface"),

    /**
     * A Java enum type.
     */
    ENUM("enum"),

    /**
     * A Java record (Java 16+).
     */
    RECORD("record"),

    /**
     * A Java annotation type.
     */
    ANNOTATION("@interface");

    private final String keyword;

    ClassType(String keyword) {
        this.keyword = keyword;
    }

    /**
     * Finds a class type by its keyword.
     *
     * @param keyword the Java keyword
     * @return the matching class type
     * @throws IllegalArgumentException if no matching type found
     */
    public static ClassType fromKeyword(String keyword) {
        return findByKeyword(keyword)
                .orElseThrow(() -> new IllegalArgumentException("Unknown class type: " + keyword));
    }

    /**
     * Finds a class type by its keyword, returning an Optional.
     *
     * @param keyword the Java keyword
     * @return an Optional containing the type, or empty if not found
     */
    public static Optional<ClassType> findByKeyword(String keyword) {
        if (keyword == null) {
            return Optional.empty();
        }
        for (ClassType type : values()) {
            if (type.keyword.equalsIgnoreCase(keyword)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the Java keyword for this type declaration.
     *
     * @return the keyword (e.g., "class", "interface"), never null
     */
    public String getKeyword() {
        return keyword;
    }

    /**
     * Checks if this type can be instantiated with 'new'.
     *
     * @return true if this type is instantiable
     */
    public boolean isInstantiable() {
        return this == CLASS || this == RECORD;
    }

    /**
     * Checks if this type can be extended.
     *
     * @return true if this type can be extended
     */
    public boolean isExtendable() {
        return this == CLASS;
    }

    /**
     * Checks if this type can be implemented.
     *
     * @return true if this type can be implemented
     */
    public boolean isImplementable() {
        return this == INTERFACE;
    }

    /**
     * Checks if this type is a data-holding type.
     *
     * @return true if this is a data-holding type
     */
    public boolean isDataType() {
        return this == CLASS || this == ENUM || this == RECORD;
    }

    @Override
    public String toString() {
        return keyword;
    }
}
