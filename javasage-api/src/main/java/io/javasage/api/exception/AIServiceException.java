package io.javasage.api.exception;

/**
 * Exception thrown when AI service operations fail.
 *
 * <p>This exception indicates problems communicating with the AI service
 * (Ollama), such as connection failures, timeouts, or invalid responses.
 *
 * @since 1.0.0
 */
public class AIServiceException extends JavaSageException {

    private final boolean retriable;

    /**
     * Constructs a new AI service exception with the specified message.
     *
     * @param message the detail message
     */
    public AIServiceException(String message) {
        super(message);
        this.retriable = false;
    }

    /**
     * Constructs a new AI service exception indicating if retry is possible.
     *
     * @param message   the detail message
     * @param retriable true if the operation can be retried
     */
    public AIServiceException(String message, boolean retriable) {
        super(message);
        this.retriable = retriable;
    }

    /**
     * Constructs a new AI service exception with the specified message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
        this.retriable = false;
    }

    /**
     * Constructs a new AI service exception with retriable flag and cause.
     *
     * @param message   the detail message
     * @param retriable true if the operation can be retried
     * @param cause     the cause of this exception
     */
    public AIServiceException(String message, boolean retriable, Throwable cause) {
        super(message, cause);
        this.retriable = retriable;
    }

    /**
     * Returns whether the failed operation can be retried.
     *
     * <p>Retriable failures include transient network issues or temporary
     * service unavailability. Non-retriable failures include invalid
     * requests or authentication errors.
     *
     * @return true if retry may succeed, false otherwise
     */
    public boolean isRetriable() {
        return retriable;
    }
}
