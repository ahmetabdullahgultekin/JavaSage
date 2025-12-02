package io.javasage.core.plugin;

import io.javasage.core.rule.Rule;
import io.javasage.core.rule.RuleEngine;

import java.nio.file.Path;
import java.util.Map;

/**
 * Context provided to plugins during initialization.
 *
 * <p>Provides access to JavaSage services and configuration that plugins
 * may need to function.
 *
 * @since 1.0.0
 */
public interface PluginContext {

    /**
     * Gets the JavaSage version.
     *
     * @return the version string
     */
    String getJavaSageVersion();

    /**
     * Gets the rule engine for registering custom rules.
     *
     * @return the rule engine
     */
    RuleEngine getRuleEngine();

    /**
     * Registers a custom rule with the engine.
     *
     * @param rule the rule to register
     */
    default void registerRule(Rule rule) {
        getRuleEngine().register(rule);
    }

    /**
     * Gets the plugin data directory.
     *
     * <p>Plugins can use this directory to store configuration and cache data.
     *
     * @param pluginId the plugin ID
     * @return the data directory path
     */
    Path getPluginDataDirectory(String pluginId);

    /**
     * Gets configuration properties for a plugin.
     *
     * @param pluginId the plugin ID
     * @return the configuration map
     */
    Map<String, Object> getPluginConfiguration(String pluginId);

    /**
     * Logs an info message.
     *
     * @param message the message
     */
    void logInfo(String message);

    /**
     * Logs a warning message.
     *
     * @param message the message
     */
    void logWarning(String message);

    /**
     * Logs an error message.
     *
     * @param message the message
     */
    void logError(String message);
}
