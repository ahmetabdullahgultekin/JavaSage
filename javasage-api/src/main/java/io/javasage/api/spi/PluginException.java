package io.javasage.api.spi;

import io.javasage.api.exception.JavaSageException;

/**
 * Exception thrown when plugin operations fail.
 *
 * <p>This exception indicates problems with plugin initialization,
 * registration, or operation.
 *
 * @since 1.0.0
 */
public class PluginException extends JavaSageException {

    private final String pluginId;

    /**
     * Constructs a new plugin exception with the specified message.
     *
     * @param message the detail message
     */
    public PluginException(String message) {
        super(message);
        this.pluginId = null;
    }

    /**
     * Constructs a new plugin exception with plugin ID and message.
     *
     * @param pluginId the ID of the plugin that caused the exception
     * @param message  the detail message
     */
    public PluginException(String pluginId, String message) {
        super(formatMessage(pluginId, message));
        this.pluginId = pluginId;
    }

    /**
     * Constructs a new plugin exception with message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public PluginException(String message, Throwable cause) {
        super(message, cause);
        this.pluginId = null;
    }

    /**
     * Constructs a new plugin exception with plugin ID, message, and cause.
     *
     * @param pluginId the ID of the plugin that caused the exception
     * @param message  the detail message
     * @param cause    the cause of this exception
     */
    public PluginException(String pluginId, String message, Throwable cause) {
        super(formatMessage(pluginId, message), cause);
        this.pluginId = pluginId;
    }

    /**
     * Returns the ID of the plugin that caused this exception.
     *
     * @return the plugin ID, or null if not associated with a specific plugin
     */
    public String getPluginId() {
        return pluginId;
    }

    private static String formatMessage(String pluginId, String message) {
        if (pluginId == null || pluginId.isEmpty()) {
            return message;
        }
        return String.format("[%s] %s", pluginId, message);
    }
}
