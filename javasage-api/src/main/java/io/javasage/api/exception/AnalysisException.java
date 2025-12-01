package io.javasage.api.exception;

/**
 * Exception thrown when code analysis fails.
 *
 * <p>This exception indicates that an error occurred during code analysis,
 * such as dependency resolution failures or metric calculation errors.
 *
 * @since 1.0.0
 */
public class AnalysisException extends JavaSageException {

    /**
     * Constructs a new analysis exception with the specified message.
     *
     * @param message the detail message
     */
    public AnalysisException(String message) {
        super(message);
    }

    /**
     * Constructs a new analysis exception with the specified message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public AnalysisException(String message, Throwable cause) {
        super(message, cause);
    }
}
