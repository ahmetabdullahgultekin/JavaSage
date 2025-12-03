package io.javasage.core.plugin;

import io.javasage.core.rule.Rule;
import io.javasage.core.rule.RuleEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.stream.Stream;

/**
 * Manages plugin lifecycle and discovery.
 *
 * <p>Plugins can be loaded from:
 * <ul>
 *   <li>ServiceLoader (classpath)</li>
 *   <li>Plugin directory (JAR files)</li>
 * </ul>
 *
 * @since 1.0.0
 */
public class PluginManager {

    private static final Logger log = LoggerFactory.getLogger(PluginManager.class);
    private static final String PLUGIN_DIR = ".javasage/plugins";

    private final Map<String, Plugin> plugins;
    private final Map<String, Plugin.PluginState> pluginStates;
    private final RuleEngine ruleEngine;
    private final Path pluginDirectory;
    private final Path dataDirectory;

    /**
     * Creates a PluginManager with default settings.
     *
     * @param ruleEngine the rule engine for plugin rule registration
     */
    public PluginManager(RuleEngine ruleEngine) {
        this(ruleEngine,
             Path.of(System.getProperty("user.home"), PLUGIN_DIR),
             Path.of(System.getProperty("user.home"), ".javasage/data"));
    }

    /**
     * Creates a PluginManager with custom directories.
     *
     * @param ruleEngine      the rule engine
     * @param pluginDirectory directory to scan for plugins
     * @param dataDirectory   directory for plugin data
     */
    public PluginManager(RuleEngine ruleEngine, Path pluginDirectory, Path dataDirectory) {
        this.plugins = new HashMap<>();
        this.pluginStates = new HashMap<>();
        this.ruleEngine = ruleEngine;
        this.pluginDirectory = pluginDirectory;
        this.dataDirectory = dataDirectory;
    }

    /**
     * Discovers and loads all available plugins.
     *
     * @return list of loaded plugin IDs
     */
    public List<String> discoverAndLoad() {
        List<String> loaded = new ArrayList<>();

        // Load from ServiceLoader (classpath)
        ServiceLoader<Plugin> servicePlugins = ServiceLoader.load(Plugin.class);
        for (Plugin plugin : servicePlugins) {
            if (loadPlugin(plugin)) {
                loaded.add(plugin.getId());
            }
        }

        // Load from plugin directory
        if (Files.exists(pluginDirectory)) {
            try (Stream<Path> paths = Files.list(pluginDirectory)) {
                paths.filter(p -> p.toString().endsWith(".jar"))
                     .forEach(this::loadFromJar);
            } catch (IOException e) {
                log.warn("Failed to scan plugin directory: {}", e.getMessage());
            }
        }

        log.info("Loaded {} plugins", loaded.size());
        return loaded;
    }

    /**
     * Loads a plugin.
     *
     * @param plugin the plugin to load
     * @return true if loaded successfully
     */
    public boolean loadPlugin(Plugin plugin) {
        String id = plugin.getId();

        if (plugins.containsKey(id)) {
            log.warn("Plugin already loaded: {}", id);
            return false;
        }

        try {
            PluginContext context = createContext(id);
            plugin.initialize(context);
            plugins.put(id, plugin);
            pluginStates.put(id, Plugin.PluginState.ACTIVE);
            log.info("Loaded plugin: {} v{}", plugin.getName(), plugin.getVersion());
            return true;
        } catch (PluginException e) {
            log.error("Failed to load plugin {}: {}", id, e.getMessage());
            pluginStates.put(id, Plugin.PluginState.FAILED);
            return false;
        }
    }

    /**
     * Unloads a plugin.
     *
     * @param pluginId the plugin ID
     * @return true if unloaded successfully
     */
    public boolean unloadPlugin(String pluginId) {
        Plugin plugin = plugins.get(pluginId);
        if (plugin == null) {
            return false;
        }

        try {
            plugin.shutdown();
            plugins.remove(pluginId);
            pluginStates.put(pluginId, Plugin.PluginState.STOPPED);
            log.info("Unloaded plugin: {}", pluginId);
            return true;
        } catch (Exception e) {
            log.error("Error unloading plugin {}: {}", pluginId, e.getMessage());
            return false;
        }
    }

    /**
     * Gets all loaded plugins.
     *
     * @return unmodifiable collection of plugins
     */
    public Collection<Plugin> getPlugins() {
        return Collections.unmodifiableCollection(plugins.values());
    }

    /**
     * Gets a plugin by ID.
     *
     * @param pluginId the plugin ID
     * @return the plugin, or null if not found
     */
    public Plugin getPlugin(String pluginId) {
        return plugins.get(pluginId);
    }

    /**
     * Gets the state of a plugin.
     *
     * @param pluginId the plugin ID
     * @return the plugin state
     */
    public Plugin.PluginState getPluginState(String pluginId) {
        return pluginStates.getOrDefault(pluginId, Plugin.PluginState.LOADED);
    }

    /**
     * Shuts down all plugins.
     */
    public void shutdown() {
        for (String pluginId : new ArrayList<>(plugins.keySet())) {
            unloadPlugin(pluginId);
        }
    }

    private void loadFromJar(Path jarPath) {
        try {
            URL[] urls = {jarPath.toUri().toURL()};
            try (URLClassLoader loader = new URLClassLoader(urls, getClass().getClassLoader())) {
                ServiceLoader<Plugin> serviceLoader = ServiceLoader.load(Plugin.class, loader);
                for (Plugin plugin : serviceLoader) {
                    loadPlugin(plugin);
                }
            }
        } catch (IOException e) {
            log.warn("Failed to load plugin from {}: {}", jarPath, e.getMessage());
        }
    }

    private PluginContext createContext(String pluginId) {
        return new DefaultPluginContext(pluginId);
    }

    /**
     * Default implementation of PluginContext.
     */
    private class DefaultPluginContext implements PluginContext {
        private final String pluginId;
        private final Map<String, Object> config;

        DefaultPluginContext(String pluginId) {
            this.pluginId = pluginId;
            this.config = new HashMap<>();
        }

        @Override
        public String getJavaSageVersion() {
            return "1.0.0-SNAPSHOT";
        }

        @Override
        public RuleEngine getRuleEngine() {
            return ruleEngine;
        }

        @Override
        public void registerRule(Rule rule) {
            ruleEngine.register(rule);
            log.debug("Plugin {} registered rule: {}", pluginId, rule.getId());
        }

        @Override
        public Path getPluginDataDirectory(String id) {
            Path dir = dataDirectory.resolve(id);
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                log.warn("Could not create plugin data directory: {}", e.getMessage());
            }
            return dir;
        }

        @Override
        public Map<String, Object> getPluginConfiguration(String id) {
            return config;
        }

        @Override
        public void logInfo(String message) {
            log.info("[{}] {}", pluginId, message);
        }

        @Override
        public void logWarning(String message) {
            log.warn("[{}] {}", pluginId, message);
        }

        @Override
        public void logError(String message) {
            log.error("[{}] {}", pluginId, message);
        }
    }
}
