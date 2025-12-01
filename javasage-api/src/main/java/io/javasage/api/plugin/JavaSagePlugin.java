package io.javasage.api.plugin;

/**
 * Base interface for all JavaSage plugins.
 *
 * <p>Plugins extend JavaSage functionality by providing additional
 * analyzers, generators, or processors. Implementations are discovered
 * via the Java ServiceLoader mechanism.
 *
 * <p>Plugin lifecycle:
 * <ol>
 *   <li>{@link #initialize(PluginContext)} - Called once when plugin is loaded</li>
 *   <li>Plugin methods invoked as needed</li>
 *   <li>{@link #shutdown()} - Called when JavaSage exits</li>
 * </ol>
 *
 * @since 1.0.0
 */
public interface JavaSagePlugin {

    /**
     * Returns metadata describing this plugin.
     *
     * @return plugin metadata
     */
    PluginMetadata getMetadata();

    /**
     * Initializes the plugin with the given context.
     *
     * <p>Called once when the plugin is first loaded. Plugins should
     * perform any necessary setup here.
     *
     * @param context the plugin context providing access to JavaSage services
     */
    void initialize(PluginContext context);

    /**
     * Shuts down the plugin and releases resources.
     *
     * <p>Called when JavaSage is shutting down. Plugins should clean up
     * any resources they have acquired.
     */
    void shutdown();

    /**
     * Checks if this plugin is enabled and ready to use.
     *
     * @return true if the plugin is enabled
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * Returns the priority of this plugin.
     *
     * <p>Higher priority plugins are initialized first and invoked first
     * when multiple plugins provide the same functionality.
     *
     * @return plugin priority (default 0)
     */
    default int getPriority() {
        return 0;
    }
}
