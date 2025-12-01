package io.javasage.api.model;

import java.util.Optional;
import java.util.Set;

/**
 * Java access and non-access modifiers.
 *
 * @since 1.0.0
 */
public enum Modifier {

    // Access modifiers
    PUBLIC("public"),
    PROTECTED("protected"),
    PRIVATE("private"),

    // Non-access modifiers
    STATIC("static"),
    FINAL("final"),
    ABSTRACT("abstract"),
    SYNCHRONIZED("synchronized"),
    VOLATILE("volatile"),
    TRANSIENT("transient"),
    NATIVE("native"),
    STRICTFP("strictfp"),
    DEFAULT("default"),
    SEALED("sealed"),
    NON_SEALED("non-sealed");

    /**
     * Set of access modifiers.
     */
    public static final Set<Modifier> ACCESS_MODIFIERS = Set.of(PUBLIC, PROTECTED, PRIVATE);

    /**
     * Set of class-level modifiers.
     */
    public static final Set<Modifier> CLASS_MODIFIERS = Set.of(
            PUBLIC, PROTECTED, PRIVATE, ABSTRACT, STATIC, FINAL, STRICTFP, SEALED, NON_SEALED
    );

    /**
     * Set of method-level modifiers.
     */
    public static final Set<Modifier> METHOD_MODIFIERS = Set.of(
            PUBLIC, PROTECTED, PRIVATE, ABSTRACT, STATIC, FINAL, SYNCHRONIZED, NATIVE, STRICTFP, DEFAULT
    );

    /**
     * Set of field-level modifiers.
     */
    public static final Set<Modifier> FIELD_MODIFIERS = Set.of(
            PUBLIC, PROTECTED, PRIVATE, STATIC, FINAL, TRANSIENT, VOLATILE
    );

    private final String keyword;

    Modifier(String keyword) {
        this.keyword = keyword;
    }

    /**
     * Finds a modifier by its keyword.
     *
     * @param keyword the Java keyword
     * @return the matching modifier
     * @throws IllegalArgumentException if no matching modifier found
     */
    public static Modifier fromKeyword(String keyword) {
        return findByKeyword(keyword)
                .orElseThrow(() -> new IllegalArgumentException("Unknown modifier: " + keyword));
    }

    /**
     * Finds a modifier by its keyword, returning an Optional.
     *
     * @param keyword the Java keyword
     * @return an Optional containing the modifier, or empty if not found
     */
    public static Optional<Modifier> findByKeyword(String keyword) {
        if (keyword == null) {
            return Optional.empty();
        }
        for (Modifier modifier : values()) {
            if (modifier.keyword.equals(keyword)) {
                return Optional.of(modifier);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the Java keyword for this modifier.
     *
     * @return the keyword, never null
     */
    public String getKeyword() {
        return keyword;
    }

    /**
     * Checks if this is an access modifier (public, protected, private).
     *
     * @return true if this is an access modifier
     */
    public boolean isAccessModifier() {
        return ACCESS_MODIFIERS.contains(this);
    }

    /**
     * Checks if this modifier is valid for class declarations.
     *
     * @return true if this modifier can be applied to classes
     */
    public boolean isClassModifier() {
        return CLASS_MODIFIERS.contains(this);
    }

    /**
     * Checks if this modifier is valid for method declarations.
     *
     * @return true if this modifier can be applied to methods
     */
    public boolean isMethodModifier() {
        return METHOD_MODIFIERS.contains(this);
    }

    /**
     * Checks if this modifier is valid for field declarations.
     *
     * @return true if this modifier can be applied to fields
     */
    public boolean isFieldModifier() {
        return FIELD_MODIFIERS.contains(this);
    }

    @Override
    public String toString() {
        return keyword;
    }
}
