package io.javasage.api.model;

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
     * Returns the Java keyword for this type declaration.
     *
     * @return the keyword (e.g., "class", "interface")
     */
    public String getKeyword() {
        return keyword;
    }
}
