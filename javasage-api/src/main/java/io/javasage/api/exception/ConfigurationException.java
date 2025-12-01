package io.javasage.api.exception;

/**
 * Exception thrown when configuration is invalid or cannot be loaded.
 *
 * <p>This exception indicates problems with JavaSage configuration,
 * such as missing required settings, invalid values, or file access errors.
 *
 * @since 1.0.0
 */
public class ConfigurationException extends JavaSageException {

    private final String configKey;

    /**
     * Constructs a new configuration exception with the specified message.
     *
     * @param message the detail message
     */
    public ConfigurationException(String message) {
        super(message);
        this.configKey = null;
    }

    /**
     * Constructs a new configuration exception for a specific config key.
     *
     * @param message   the detail message
     * @param configKey the configuration key that caused the error
     */
    public ConfigurationException(String message, String configKey) {
        super(formatMessage(message, configKey));
        this.configKey = configKey;
    }

    /**
     * Constructs a new configuration exception with the specified message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of this exception
     */
    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
        this.configKey = null;
    }

    private static String formatMessage(String message, String configKey) {
        if (configKey != null && !configKey.isEmpty()) {
            return String.format("Configuration error for '%s': %s", configKey, message);
        }
        return message;
    }

    /**
     * Returns the configuration key that caused the error.
     *
     * @return the config key, or null if not applicable
     */
    public String getConfigKey() {
        return configKey;
    }
}
