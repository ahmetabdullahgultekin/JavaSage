package io.javasage.core.registry;

import io.javasage.api.exception.JavaSageException;
import io.javasage.api.plugin.JavaSagePlugin;
import io.javasage.api.plugin.PluginContext;
import io.javasage.api.plugin.PluginMetadata;
import io.javasage.api.service.CodeAnalyzer;
import io.javasage.api.service.CommentGenerator;
import io.javasage.api.service.DiagramGenerator;
import io.javasage.api.service.DocumentationGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry for managing JavaSage plugins and services.
 *
 * <p>The PluginRegistry maintains a collection of loaded plugins and
 * the services they provide. It handles plugin lifecycle and dependency
 * resolution.
 *
 * @since 1.0.0
 */
public class PluginRegistry implements PluginContext {

    private static final Logger log = LoggerFactory.getLogger(PluginRegistry.class);
    private static final String VERSION = "1.0.0-SNAPSHOT";

    private final Map<String, JavaSagePlugin> plugins = new ConcurrentHashMap<>();
    private final Map<String, CodeAnalyzer> analyzers = new ConcurrentHashMap<>();
    private final Map<String, DiagramGenerator> diagramGenerators = new ConcurrentHashMap<>();
    private final Map<String, DocumentationGenerator> documentationGenerators = new ConcurrentHashMap<>();
    private final Map<String, CommentGenerator> commentGenerators = new ConcurrentHashMap<>();
    private final Map<String, String> configuration = new ConcurrentHashMap<>();
    private final Path baseDirectory;

    /**
     * Creates a new PluginRegistry.
     *
     * @param baseDirectory the base directory for JavaSage
     */
    public PluginRegistry(Path baseDirectory) {
        this.baseDirectory = baseDirectory != null ? baseDirectory : Path.of(".");
    }

    /**
     * Registers a plugin with the registry.
     *
     * @param plugin the plugin to register
     */
    public void registerPlugin(JavaSagePlugin plugin) {
        Objects.requireNonNull(plugin, "plugin must not be null");

        PluginMetadata metadata = plugin.getMetadata();
        String pluginId = metadata.getId();

        if (plugins.containsKey(pluginId)) {
            log.warn("Plugin {} is already registered, skipping", pluginId);
            return;
        }

        log.info("Registering plugin: {} v{}", metadata.getName(), metadata.getVersion());

        try {
            plugin.initialize(this);
            plugins.put(pluginId, plugin);
            log.info("Plugin {} initialized successfully", pluginId);
        } catch (Exception e) {
            log.error("Failed to initialize plugin {}: {}", pluginId, e.getMessage());
            throw new JavaSageException("Plugin initialization failed: " + pluginId, e);
        }
    }

    /**
     * Unregisters a plugin from the registry.
     *
     * @param pluginId the plugin ID to unregister
     */
    public void unregisterPlugin(String pluginId) {
        JavaSagePlugin plugin = plugins.remove(pluginId);
        if (plugin != null) {
            try {
                plugin.shutdown();
                log.info("Plugin {} unregistered and shut down", pluginId);
            } catch (Exception e) {
                log.warn("Error shutting down plugin {}: {}", pluginId, e.getMessage());
            }
        }
    }

    /**
     * Gets a plugin by ID.
     *
     * @param pluginId the plugin ID
     * @return the plugin, or empty if not found
     */
    public Optional<JavaSagePlugin> getPlugin(String pluginId) {
        return Optional.ofNullable(plugins.get(pluginId));
    }

    /**
     * Gets all registered plugins.
     *
     * @return collection of all plugins
     */
    public Collection<JavaSagePlugin> getAllPlugins() {
        return Collections.unmodifiableCollection(plugins.values());
    }

    /**
     * Shuts down all plugins.
     */
    public void shutdown() {
        log.info("Shutting down {} plugins", plugins.size());

        // Shutdown in reverse priority order
        plugins.values().stream()
                .sorted(Comparator.comparingInt(JavaSagePlugin::getPriority))
                .forEach(plugin -> {
                    try {
                        plugin.shutdown();
                    } catch (Exception e) {
                        log.warn("Error shutting down plugin: {}", e.getMessage());
                    }
                });

        plugins.clear();
        analyzers.clear();
        diagramGenerators.clear();
        documentationGenerators.clear();
        commentGenerators.clear();
    }

    /**
     * Sets a configuration value.
     *
     * @param key   the configuration key
     * @param value the configuration value
     */
    public void setConfigValue(String key, String value) {
        configuration.put(key, value);
    }

    // PluginContext implementation

    @Override
    public String getVersion() {
        return VERSION;
    }

    @Override
    public Optional<String> getConfigValue(String key) {
        return Optional.ofNullable(configuration.get(key));
    }

    @Override
    public Map<String, String> getConfigValues(String prefix) {
        Map<String, String> result = new HashMap<>();
        configuration.forEach((key, value) -> {
            if (key.startsWith(prefix)) {
                result.put(key, value);
            }
        });
        return result;
    }

    @Override
    public Path getBaseDirectory() {
        return baseDirectory;
    }

    @Override
    public Path getPluginDataDirectory(String pluginId) {
        return baseDirectory.resolve("plugins").resolve(pluginId);
    }

    @Override
    public void registerAnalyzer(CodeAnalyzer analyzer) {
        String name = analyzer.getClass().getSimpleName();
        analyzers.put(name, analyzer);
        log.debug("Registered analyzer: {}", name);
    }

    @Override
    public void registerDiagramGenerator(DiagramGenerator generator) {
        String name = generator.getClass().getSimpleName();
        diagramGenerators.put(name, generator);
        log.debug("Registered diagram generator: {}", name);
    }

    @Override
    public void registerDocumentationGenerator(DocumentationGenerator generator) {
        String name = generator.getClass().getSimpleName();
        documentationGenerators.put(name, generator);
        log.debug("Registered documentation generator: {}", name);
    }

    @Override
    public void registerCommentGenerator(CommentGenerator generator) {
        String name = generator.getClass().getSimpleName();
        commentGenerators.put(name, generator);
        log.debug("Registered comment generator: {}", name);
    }

    @Override
    public Optional<CodeAnalyzer> getAnalyzer(String name) {
        return Optional.ofNullable(analyzers.get(name));
    }

    @Override
    public Optional<DiagramGenerator> getDiagramGenerator(String name) {
        return Optional.ofNullable(diagramGenerators.get(name));
    }

    @Override
    public Optional<DocumentationGenerator> getDocumentationGenerator(String name) {
        return Optional.ofNullable(documentationGenerators.get(name));
    }

    @Override
    public Optional<CommentGenerator> getCommentGenerator(String name) {
        return Optional.ofNullable(commentGenerators.get(name));
    }

    @Override
    public void log(String message) {
        log.info(message);
    }

    @Override
    public void logDebug(String message) {
        log.debug(message);
    }

    @Override
    public void logWarn(String message) {
        log.warn(message);
    }

    @Override
    public void logError(String message) {
        log.error(message);
    }

    @Override
    public void logError(String message, Throwable throwable) {
        log.error(message, throwable);
    }

    /**
     * Gets all registered analyzers.
     */
    public Collection<CodeAnalyzer> getAllAnalyzers() {
        return Collections.unmodifiableCollection(analyzers.values());
    }

    /**
     * Gets all registered diagram generators.
     */
    public Collection<DiagramGenerator> getAllDiagramGenerators() {
        return Collections.unmodifiableCollection(diagramGenerators.values());
    }

    /**
     * Gets all registered documentation generators.
     */
    public Collection<DocumentationGenerator> getAllDocumentationGenerators() {
        return Collections.unmodifiableCollection(documentationGenerators.values());
    }

    /**
     * Gets all registered comment generators.
     */
    public Collection<CommentGenerator> getAllCommentGenerators() {
        return Collections.unmodifiableCollection(commentGenerators.values());
    }
}
