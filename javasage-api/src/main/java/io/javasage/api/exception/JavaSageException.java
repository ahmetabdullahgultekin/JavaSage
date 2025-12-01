package io.javasage.api.exception;

/**
 * Base exception for all JavaSage errors.
 *
 * <p>All JavaSage-specific exceptions extend this class, allowing callers
 * to catch all JavaSage errors with a single catch block if desired.
 *
 * @since 1.0.0
 */
public class JavaSageException extends RuntimeException {

    /**
     * Constructs a new JavaSage exception with the specified message.
     *
     * @param message the detail message
     */
    public JavaSageException(String message) {
        super(message);
    }

    /**
     * Constructs a new JavaSage exception with the specified message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public JavaSageException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new JavaSage exception with the specified cause.
     *
     * @param cause the cause of this exception
     */
    public JavaSageException(Throwable cause) {
        super(cause);
    }
}
