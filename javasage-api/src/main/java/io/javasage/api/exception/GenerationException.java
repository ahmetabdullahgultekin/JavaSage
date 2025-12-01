package io.javasage.api.exception;

/**
 * Exception thrown when output generation fails.
 *
 * <p>This exception indicates that documentation, diagrams, or other
 * output could not be generated, typically due to I/O errors or
 * template processing failures.
 *
 * @since 1.0.0
 */
public class GenerationException extends JavaSageException {

    /**
     * Constructs a new generation exception with the specified message.
     *
     * @param message the detail message
     */
    public GenerationException(String message) {
        super(message);
    }

    /**
     * Constructs a new generation exception with the specified message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public GenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
