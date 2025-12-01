package io.javasage.api.spi;

import io.javasage.api.config.JavaSageConfig;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Context provided to plugins during initialization and operation.
 *
 * <p>The context provides access to JavaSage services, configuration,
 * and other plugins. Plugins should use this context rather than
 * directly accessing global state.
 *
 * @since 1.0.0
 */
public interface PluginContext {

    /**
     * Returns the current JavaSage configuration.
     *
     * @return the configuration, never null
     */
    JavaSageConfig getConfiguration();

    /**
     * Returns the base directory for plugin data.
     *
     * <p>Plugins can use this directory to store persistent data.
     * The directory is created if it doesn't exist.
     *
     * @param pluginId the plugin ID
     * @return the plugin data directory, never null
     */
    Path getPluginDataDirectory(String pluginId);

    /**
     * Registers a service provided by this plugin.
     *
     * <p>Other plugins and JavaSage core can look up services by type.
     *
     * @param <T>         the service type
     * @param serviceType the service interface class
     * @param service     the service implementation
     * @throws IllegalArgumentException if serviceType or service is null
     */
    <T> void registerService(Class<T> serviceType, T service);

    /**
     * Looks up a service by type.
     *
     * @param <T>         the service type
     * @param serviceType the service interface class
     * @return an Optional containing the service, or empty if not registered
     * @throws IllegalArgumentException if serviceType is null
     */
    <T> Optional<T> getService(Class<T> serviceType);

    /**
     * Looks up a plugin by ID.
     *
     * @param pluginId the plugin ID
     * @return an Optional containing the plugin, or empty if not found
     * @throws IllegalArgumentException if pluginId is null or empty
     */
    Optional<Plugin> getPlugin(String pluginId);

    /**
     * Returns the JavaSage version.
     *
     * @return the version string, never null
     */
    String getJavaSageVersion();

    /**
     * Logs a message at INFO level.
     *
     * @param message the message to log
     */
    void log(String message);

    /**
     * Logs a message at the specified level.
     *
     * @param level   the log level (DEBUG, INFO, WARN, ERROR)
     * @param message the message to log
     */
    void log(String level, String message);

    /**
     * Logs a message with an exception.
     *
     * @param level     the log level
     * @param message   the message to log
     * @param throwable the exception to log
     */
    void log(String level, String message, Throwable throwable);
}
