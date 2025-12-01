package io.javasage.api.plugin;

import io.javasage.api.service.CodeAnalyzer;
import io.javasage.api.service.CommentGenerator;
import io.javasage.api.service.DiagramGenerator;
import io.javasage.api.service.DocumentationGenerator;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

/**
 * Context provided to plugins during initialization and execution.
 *
 * <p>The PluginContext provides access to JavaSage services, configuration,
 * and utility methods that plugins may need.
 *
 * @since 1.0.0
 */
public interface PluginContext {

    /**
     * Gets the JavaSage version.
     *
     * @return the version string
     */
    String getVersion();

    /**
     * Gets the configuration value for a key.
     *
     * @param key the configuration key
     * @return the configuration value, or empty if not set
     */
    Optional<String> getConfigValue(String key);

    /**
     * Gets all configuration values with a given prefix.
     *
     * @param prefix the key prefix
     * @return map of configuration values
     */
    Map<String, String> getConfigValues(String prefix);

    /**
     * Gets the base directory for JavaSage.
     *
     * @return the base directory path
     */
    Path getBaseDirectory();

    /**
     * Gets the plugin data directory for storing plugin-specific data.
     *
     * @param pluginId the plugin id
     * @return the plugin data directory path
     */
    Path getPluginDataDirectory(String pluginId);

    /**
     * Registers a code analyzer provided by this plugin.
     *
     * @param analyzer the analyzer to register
     */
    void registerAnalyzer(CodeAnalyzer analyzer);

    /**
     * Registers a diagram generator provided by this plugin.
     *
     * @param generator the generator to register
     */
    void registerDiagramGenerator(DiagramGenerator generator);

    /**
     * Registers a documentation generator provided by this plugin.
     *
     * @param generator the generator to register
     */
    void registerDocumentationGenerator(DocumentationGenerator generator);

    /**
     * Registers a comment generator provided by this plugin.
     *
     * @param generator the generator to register
     */
    void registerCommentGenerator(CommentGenerator generator);

    /**
     * Gets a registered analyzer by name.
     *
     * @param name the analyzer name
     * @return the analyzer, or empty if not found
     */
    Optional<CodeAnalyzer> getAnalyzer(String name);

    /**
     * Gets a registered diagram generator by name.
     *
     * @param name the generator name
     * @return the generator, or empty if not found
     */
    Optional<DiagramGenerator> getDiagramGenerator(String name);

    /**
     * Gets a registered documentation generator by name.
     *
     * @param name the generator name
     * @return the generator, or empty if not found
     */
    Optional<DocumentationGenerator> getDocumentationGenerator(String name);

    /**
     * Gets a registered comment generator by name.
     *
     * @param name the generator name
     * @return the generator, or empty if not found
     */
    Optional<CommentGenerator> getCommentGenerator(String name);

    /**
     * Logs a message at INFO level.
     *
     * @param message the message to log
     */
    void log(String message);

    /**
     * Logs a message at DEBUG level.
     *
     * @param message the message to log
     */
    void logDebug(String message);

    /**
     * Logs a message at WARN level.
     *
     * @param message the message to log
     */
    void logWarn(String message);

    /**
     * Logs a message at ERROR level.
     *
     * @param message the message to log
     */
    void logError(String message);

    /**
     * Logs an error with an exception.
     *
     * @param message   the message to log
     * @param throwable the exception
     */
    void logError(String message, Throwable throwable);
}
