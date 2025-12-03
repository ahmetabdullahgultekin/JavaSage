package io.javasage.core.plugin;

/**
 * Interface for JavaSage plugins.
 *
 * <p>Plugins extend JavaSage functionality by providing custom analyzers,
 * generators, or processors. Plugins are loaded via {@link java.util.ServiceLoader}.
 *
 * @since 1.0.0
 */
public interface Plugin {

    /**
     * Gets the unique identifier for this plugin.
     *
     * @return the plugin ID
     */
    String getId();

    /**
     * Gets the human-readable name of this plugin.
     *
     * @return the plugin name
     */
    String getName();

    /**
     * Gets the plugin version.
     *
     * @return the version string
     */
    String getVersion();

    /**
     * Gets a description of what this plugin does.
     *
     * @return the description
     */
    String getDescription();

    /**
     * Initializes the plugin.
     *
     * <p>Called once when the plugin is loaded. Use this to perform
     * any setup required before the plugin can be used.
     *
     * @param context the plugin context
     * @throws PluginException if initialization fails
     */
    void initialize(PluginContext context) throws PluginException;

    /**
     * Shuts down the plugin.
     *
     * <p>Called when the plugin is being unloaded. Use this to release
     * any resources held by the plugin.
     */
    default void shutdown() {
        // Default no-op
    }

    /**
     * Gets the plugin's lifecycle state.
     *
     * @return the current state
     */
    default PluginState getState() {
        return PluginState.ACTIVE;
    }

    /**
     * Plugin lifecycle states.
     */
    enum PluginState {
        /** Plugin is loaded but not yet initialized */
        LOADED,
        /** Plugin is initialized and active */
        ACTIVE,
        /** Plugin failed to initialize */
        FAILED,
        /** Plugin has been shut down */
        STOPPED
    }
}
