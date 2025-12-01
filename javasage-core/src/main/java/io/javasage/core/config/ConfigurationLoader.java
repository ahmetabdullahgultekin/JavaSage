package io.javasage.core.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.javasage.api.exception.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Loads JavaSage configuration from YAML files.
 *
 * <p>Configuration is loaded with the following priority (highest to lowest):
 * <ol>
 *   <li>Explicitly specified config file path</li>
 *   <li>./javasage.yaml (current directory)</li>
 *   <li>~/.javasage/config.yaml (user home)</li>
 *   <li>Built-in defaults</li>
 * </ol>
 *
 * @since 1.0.0
 */
public class ConfigurationLoader {

    private static final Logger log = LoggerFactory.getLogger(ConfigurationLoader.class);

    private static final String DEFAULT_CONFIG_NAME = "javasage.yaml";
    private static final String USER_CONFIG_DIR = ".javasage";
    private static final String USER_CONFIG_NAME = "config.yaml";

    private final ObjectMapper yamlMapper;

    /**
     * Creates a new ConfigurationLoader.
     */
    public ConfigurationLoader() {
        this.yamlMapper = new ObjectMapper(new YAMLFactory());
        this.yamlMapper.setPropertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE);
        this.yamlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Loads configuration from the specified path.
     *
     * @param configPath the path to the configuration file
     * @return the loaded configuration
     * @throws ConfigurationException if loading fails
     */
    public JavaSageConfiguration load(Path configPath) {
        if (configPath == null || !Files.exists(configPath)) {
            throw new ConfigurationException("Configuration file not found: " + configPath);
        }

        log.info("Loading configuration from: {}", configPath);
        try {
            return yamlMapper.readValue(configPath.toFile(), JavaSageConfiguration.class);
        } catch (IOException e) {
            throw new ConfigurationException("Failed to parse configuration file: " + configPath, e);
        }
    }

    /**
     * Loads configuration from default locations.
     *
     * <p>Searches for configuration in the following order:
     * <ol>
     *   <li>./javasage.yaml</li>
     *   <li>~/.javasage/config.yaml</li>
     *   <li>Returns default configuration if no file found</li>
     * </ol>
     *
     * @return the loaded configuration
     */
    public JavaSageConfiguration loadWithDefaults() {
        // Try current directory first
        Path currentDirConfig = Path.of(DEFAULT_CONFIG_NAME);
        if (Files.exists(currentDirConfig)) {
            log.info("Loading configuration from: {}", currentDirConfig.toAbsolutePath());
            try {
                return load(currentDirConfig);
            } catch (ConfigurationException e) {
                log.warn("Failed to load config from {}: {}", currentDirConfig, e.getMessage());
            }
        }

        // Try user home directory
        Path userConfig = getUserConfigPath();
        if (userConfig != null && Files.exists(userConfig)) {
            log.info("Loading configuration from: {}", userConfig);
            try {
                return load(userConfig);
            } catch (ConfigurationException e) {
                log.warn("Failed to load config from {}: {}", userConfig, e.getMessage());
            }
        }

        // Return default configuration
        log.info("No configuration file found, using defaults");
        return new JavaSageConfiguration();
    }

    /**
     * Loads configuration, preferring the specified path if provided.
     *
     * @param configPath optional path to configuration file
     * @return the loaded configuration
     */
    public JavaSageConfiguration load(Optional<Path> configPath) {
        if (configPath.isPresent() && Files.exists(configPath.get())) {
            return load(configPath.get());
        }
        return loadWithDefaults();
    }

    /**
     * Loads configuration from an input stream.
     *
     * @param inputStream the input stream to read from
     * @return the loaded configuration
     * @throws ConfigurationException if loading fails
     */
    public JavaSageConfiguration load(InputStream inputStream) {
        try {
            return yamlMapper.readValue(inputStream, JavaSageConfiguration.class);
        } catch (IOException e) {
            throw new ConfigurationException("Failed to parse configuration", e);
        }
    }

    /**
     * Validates a configuration object.
     *
     * @param config the configuration to validate
     * @throws ConfigurationException if validation fails
     */
    public void validate(JavaSageConfiguration config) {
        if (config == null) {
            throw new ConfigurationException("Configuration cannot be null");
        }

        // Validate AI configuration
        if (config.getAi().isEnabled()) {
            String endpoint = config.getAi().getOllama().getEndpoint();
            if (endpoint == null || endpoint.isBlank()) {
                throw new ConfigurationException("AI is enabled but Ollama endpoint is not configured");
            }

            // Validate endpoint is in allowed hosts
            if (!config.getSecurity().isAllowExternalConnections()) {
                boolean allowed = config.getSecurity().getAllowedHosts().stream()
                        .anyMatch(host -> endpoint.contains(host));
                if (!allowed) {
                    log.warn("Ollama endpoint {} may not be in allowed hosts", endpoint);
                }
            }
        }

        // Validate parser configuration
        int javaVersion = config.getAnalysis().getParser().getJavaVersion();
        if (javaVersion < 8 || javaVersion > 23) {
            throw new ConfigurationException("Invalid Java version: " + javaVersion +
                    ". Supported versions are 8-23.");
        }
    }

    /**
     * Generates a default configuration file.
     *
     * @param outputPath the path to write the configuration to
     * @throws ConfigurationException if writing fails
     */
    public void generateDefaultConfig(Path outputPath) {
        JavaSageConfiguration defaultConfig = new JavaSageConfiguration();
        try {
            yamlMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(outputPath.toFile(), defaultConfig);
            log.info("Generated default configuration at: {}", outputPath);
        } catch (IOException e) {
            throw new ConfigurationException("Failed to write configuration file", e);
        }
    }

    private Path getUserConfigPath() {
        String userHome = System.getProperty("user.home");
        if (userHome != null) {
            return Path.of(userHome, USER_CONFIG_DIR, USER_CONFIG_NAME);
        }
        return null;
    }
}
