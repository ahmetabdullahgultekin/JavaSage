package io.javasage.api.model;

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

    private final String keyword;

    Modifier(String keyword) {
        this.keyword = keyword;
    }

    /**
     * Returns the Java keyword for this modifier.
     *
     * @return the keyword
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
        return this == PUBLIC || this == PROTECTED || this == PRIVATE;
    }

    @Override
    public String toString() {
        return keyword;
    }
}
