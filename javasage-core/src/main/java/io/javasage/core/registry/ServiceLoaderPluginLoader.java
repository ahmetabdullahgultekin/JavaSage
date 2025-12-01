package io.javasage.core.registry;

import io.javasage.api.plugin.JavaSagePlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;

/**
 * Loads JavaSage plugins using the Java ServiceLoader mechanism.
 *
 * <p>Plugins are discovered by placing a file named
 * {@code META-INF/services/io.javasage.api.plugin.JavaSagePlugin}
 * containing the fully qualified class names of plugin implementations.
 *
 * @since 1.0.0
 */
public class ServiceLoaderPluginLoader {

    private static final Logger log = LoggerFactory.getLogger(ServiceLoaderPluginLoader.class);

    private final ClassLoader classLoader;

    /**
     * Creates a new ServiceLoaderPluginLoader using the context class loader.
     */
    public ServiceLoaderPluginLoader() {
        this(Thread.currentThread().getContextClassLoader());
    }

    /**
     * Creates a new ServiceLoaderPluginLoader with a specific class loader.
     *
     * @param classLoader the class loader to use for loading plugins
     */
    public ServiceLoaderPluginLoader(ClassLoader classLoader) {
        this.classLoader = classLoader != null ? classLoader :
                ServiceLoaderPluginLoader.class.getClassLoader();
    }

    /**
     * Discovers and loads all available plugins.
     *
     * @return list of loaded plugins
     */
    public List<JavaSagePlugin> loadPlugins() {
        log.info("Discovering plugins via ServiceLoader...");

        List<JavaSagePlugin> plugins = new ArrayList<>();
        ServiceLoader<JavaSagePlugin> serviceLoader = ServiceLoader.load(
                JavaSagePlugin.class, classLoader);

        for (JavaSagePlugin plugin : serviceLoader) {
            try {
                log.info("Discovered plugin: {} v{}",
                        plugin.getMetadata().getName(),
                        plugin.getMetadata().getVersion());
                plugins.add(plugin);
            } catch (Exception e) {
                log.error("Failed to load plugin: {}", e.getMessage());
            }
        }

        // Sort by priority (higher priority first)
        plugins.sort(Comparator.comparingInt(JavaSagePlugin::getPriority).reversed());

        log.info("Discovered {} plugins", plugins.size());
        return plugins;
    }

    /**
     * Loads plugins and registers them with a registry.
     *
     * @param registry the registry to register plugins with
     * @return number of plugins registered
     */
    public int loadAndRegister(PluginRegistry registry) {
        Objects.requireNonNull(registry, "registry must not be null");

        List<JavaSagePlugin> plugins = loadPlugins();
        int registered = 0;

        for (JavaSagePlugin plugin : plugins) {
            try {
                if (plugin.isEnabled()) {
                    registry.registerPlugin(plugin);
                    registered++;
                } else {
                    log.info("Plugin {} is disabled, skipping", plugin.getMetadata().getId());
                }
            } catch (Exception e) {
                log.error("Failed to register plugin {}: {}",
                        plugin.getMetadata().getId(), e.getMessage());
            }
        }

        return registered;
    }

    /**
     * Checks if a specific plugin is available.
     *
     * @param pluginId the plugin ID to check
     * @return true if the plugin is available
     */
    public boolean isPluginAvailable(String pluginId) {
        return loadPlugins().stream()
                .anyMatch(p -> p.getMetadata().getId().equals(pluginId));
    }

    /**
     * Gets plugin metadata for all available plugins without initializing them.
     *
     * @return list of plugin metadata
     */
    public List<io.javasage.api.plugin.PluginMetadata> getAvailablePluginMetadata() {
        List<io.javasage.api.plugin.PluginMetadata> metadata = new ArrayList<>();

        ServiceLoader<JavaSagePlugin> serviceLoader = ServiceLoader.load(
                JavaSagePlugin.class, classLoader);

        for (JavaSagePlugin plugin : serviceLoader) {
            try {
                metadata.add(plugin.getMetadata());
            } catch (Exception e) {
                log.warn("Failed to get metadata for plugin: {}", e.getMessage());
            }
        }

        return metadata;
    }
}
