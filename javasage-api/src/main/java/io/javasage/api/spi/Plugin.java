package io.javasage.api.spi;

/**
 * Service Provider Interface for JavaSage plugins.
 *
 * <p>Plugins extend JavaSage functionality by providing custom analyzers,
 * generators, or processors. Implementations are discovered via
 * {@link java.util.ServiceLoader}.
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Implementations must have a public no-argument constructor</li>
 *   <li>Implementations must be thread-safe</li>
 *   <li>Implementations should be lightweight in construction</li>
 * </ul>
 *
 * <h2>Plugin Lifecycle</h2>
 * <ol>
 *   <li>Discovery via ServiceLoader</li>
 *   <li>{@link #initialize(PluginContext)} called once</li>
 *   <li>Plugin methods called as needed</li>
 *   <li>{@link #shutdown()} called on application exit</li>
 * </ol>
 *
 * @since 1.0.0
 */
public interface Plugin {

    /**
     * Returns the unique identifier for this plugin.
     *
     * <p>The ID should be stable across versions and follow the format
     * {@code groupId:artifactId} (e.g., "io.javasage:plantuml-diagrams").
     *
     * @return the plugin ID, never null or empty
     */
    String getId();

    /**
     * Returns the human-readable name of this plugin.
     *
     * @return the plugin name, never null or empty
     */
    String getName();

    /**
     * Returns the version of this plugin.
     *
     * <p>Version should follow semantic versioning (e.g., "1.0.0").
     *
     * @return the plugin version, never null or empty
     */
    String getVersion();

    /**
     * Returns a brief description of this plugin's functionality.
     *
     * @return the plugin description, never null
     */
    default String getDescription() {
        return "";
    }

    /**
     * Initializes the plugin with the given context.
     *
     * <p>This method is called once after the plugin is discovered and before
     * any other plugin methods are called. Plugins should perform any necessary
     * setup here, such as loading configuration or initializing resources.
     *
     * @param context the plugin context providing access to JavaSage services, never null
     * @throws PluginException if initialization fails
     */
    void initialize(PluginContext context) throws PluginException;

    /**
     * Shuts down the plugin and releases any resources.
     *
     * <p>This method is called when the application is shutting down.
     * Plugins should release any resources (connections, threads, etc.) here.
     */
    default void shutdown() {
        // Default implementation does nothing
    }

    /**
     * Returns whether this plugin is currently enabled.
     *
     * <p>Disabled plugins are not used even if loaded.
     *
     * @return true if the plugin is enabled
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * Returns the priority of this plugin for ordering.
     *
     * <p>Higher values mean higher priority. Plugins with higher priority
     * are initialized first and their services are preferred when multiple
     * plugins provide the same functionality.
     *
     * @return the priority value, default is 0
     */
    default int getPriority() {
        return 0;
    }
}
