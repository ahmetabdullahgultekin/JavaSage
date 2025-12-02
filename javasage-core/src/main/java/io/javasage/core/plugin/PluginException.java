package io.javasage.core.plugin;

/**
 * Exception thrown when plugin operations fail.
 *
 * @since 1.0.0
 */
public class PluginException extends Exception {

    private final String pluginId;

    /**
     * Creates a new PluginException.
     *
     * @param pluginId the plugin ID
     * @param message  the error message
     */
    public PluginException(String pluginId, String message) {
        super(message);
        this.pluginId = pluginId;
    }

    /**
     * Creates a new PluginException with a cause.
     *
     * @param pluginId the plugin ID
     * @param message  the error message
     * @param cause    the underlying cause
     */
    public PluginException(String pluginId, String message, Throwable cause) {
        super(message, cause);
        this.pluginId = pluginId;
    }

    /**
     * Gets the ID of the plugin that caused the exception.
     *
     * @return the plugin ID
     */
    public String getPluginId() {
        return pluginId;
    }

    @Override
    public String toString() {
        return "PluginException[" + pluginId + "]: " + getMessage();
    }
}
