package io.javasage.core.config;

import io.javasage.api.exception.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Validates JavaSage configuration with detailed error messages.
 *
 * <p>This validator performs comprehensive checks on configuration values
 * and provides helpful error messages for invalid configurations.
 *
 * @since 1.0.0
 */
public class ConfigurationValidator {

    private static final Logger log = LoggerFactory.getLogger(ConfigurationValidator.class);

    private static final int MIN_JAVA_VERSION = 8;
    private static final int MAX_JAVA_VERSION = 23;
    private static final Set<String> VALID_OUTPUT_FORMATS = Set.of("png", "svg", "eps", "pdf");
    private static final Set<String> VALID_DOC_FORMATS = Set.of("markdown", "html", "asciidoc");
    private static final Set<String> VALID_LOG_LEVELS = Set.of("TRACE", "DEBUG", "INFO", "WARN", "ERROR", "OFF");
    private static final Set<String> VALID_PROVIDERS = Set.of("ollama", "openai", "anthropic", "local");

    /**
     * Validation result containing all errors and warnings.
     */
    public static class ValidationResult {
        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        public void addError(String message) {
            errors.add(message);
        }

        public void addWarning(String message) {
            warnings.add(message);
        }

        public boolean hasErrors() {
            return !errors.isEmpty();
        }

        public boolean hasWarnings() {
            return !warnings.isEmpty();
        }

        public List<String> getErrors() {
            return List.copyOf(errors);
        }

        public List<String> getWarnings() {
            return List.copyOf(warnings);
        }

        public boolean isValid() {
            return errors.isEmpty();
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (!errors.isEmpty()) {
                sb.append("Errors:\n");
                errors.forEach(e -> sb.append("  - ").append(e).append("\n"));
            }
            if (!warnings.isEmpty()) {
                sb.append("Warnings:\n");
                warnings.forEach(w -> sb.append("  - ").append(w).append("\n"));
            }
            return sb.toString();
        }
    }

    /**
     * Validates a configuration and returns detailed results.
     *
     * @param config the configuration to validate
     * @return the validation result
     */
    public ValidationResult validate(JavaSageConfiguration config) {
        ValidationResult result = new ValidationResult();

        if (config == null) {
            result.addError("Configuration cannot be null");
            return result;
        }

        validateSecurity(config.getSecurity(), result);
        validateAI(config.getAi(), result);
        validateAnalysis(config.getAnalysis(), result);
        validateDiagrams(config.getDiagrams(), result);
        validateDocumentation(config.getDocumentation(), result);
        validateCli(config.getCli(), result);
        validateLogging(config.getLogging(), result);

        if (result.hasErrors()) {
            log.warn("Configuration validation found {} errors", result.getErrors().size());
        }
        if (result.hasWarnings()) {
            log.info("Configuration validation found {} warnings", result.getWarnings().size());
        }

        return result;
    }

    /**
     * Validates a configuration and throws an exception if invalid.
     *
     * @param config the configuration to validate
     * @throws ConfigurationException if validation fails
     */
    public void validateOrThrow(JavaSageConfiguration config) {
        ValidationResult result = validate(config);
        if (result.hasErrors()) {
            throw new ConfigurationException("Configuration validation failed:\n" + result);
        }
    }

    private void validateSecurity(JavaSageConfiguration.SecurityConfig security, ValidationResult result) {
        if (security == null) {
            result.addError("security: section is required");
            return;
        }

        if (security.getAllowedHosts() == null || security.getAllowedHosts().isEmpty()) {
            result.addWarning("security.allowed-hosts: empty list means no hosts are allowed");
        }

        if (security.isAllowExternalConnections()) {
            result.addWarning("security.allow-external-connections: enabled - external connections are allowed");
        }
    }

    private void validateAI(JavaSageConfiguration.AIConfig ai, ValidationResult result) {
        if (ai == null) {
            result.addError("ai: section is required");
            return;
        }

        // Validate provider
        if (ai.getProvider() != null && !VALID_PROVIDERS.contains(ai.getProvider().toLowerCase())) {
            result.addWarning("ai.provider: '" + ai.getProvider() +
                    "' is not a recognized provider. Valid values: " + VALID_PROVIDERS);
        }

        // Validate Ollama config if AI is enabled
        if (ai.isEnabled()) {
            validateOllama(ai.getOllama(), result);
            validateModels(ai.getModels(), result);
        }
    }

    private void validateOllama(JavaSageConfiguration.OllamaConfig ollama, ValidationResult result) {
        if (ollama == null) {
            result.addError("ai.ollama: section is required when AI is enabled");
            return;
        }

        String endpoint = ollama.getEndpoint();
        if (endpoint == null || endpoint.isBlank()) {
            result.addError("ai.ollama.endpoint: must be specified");
        } else {
            try {
                URL url = new URL(endpoint);
                String protocol = url.getProtocol();
                if (!protocol.equals("http") && !protocol.equals("https")) {
                    result.addError("ai.ollama.endpoint: must use http or https protocol");
                }
            } catch (MalformedURLException e) {
                result.addError("ai.ollama.endpoint: invalid URL '" + endpoint + "' - " + e.getMessage());
            }
        }

        if (ollama.getConnectionTimeoutSeconds() <= 0) {
            result.addError("ai.ollama.connection-timeout-seconds: must be positive");
        } else if (ollama.getConnectionTimeoutSeconds() > 300) {
            result.addWarning("ai.ollama.connection-timeout-seconds: very high value (" +
                    ollama.getConnectionTimeoutSeconds() + "s)");
        }

        if (ollama.getReadTimeoutSeconds() <= 0) {
            result.addError("ai.ollama.read-timeout-seconds: must be positive");
        } else if (ollama.getReadTimeoutSeconds() > 600) {
            result.addWarning("ai.ollama.read-timeout-seconds: very high value (" +
                    ollama.getReadTimeoutSeconds() + "s)");
        }

        if (ollama.getRetry() != null) {
            if (ollama.getRetry().getMaxAttempts() < 1) {
                result.addError("ai.ollama.retry.max-attempts: must be at least 1");
            }
            if (ollama.getRetry().getBackoffSeconds() < 0) {
                result.addError("ai.ollama.retry.backoff-seconds: cannot be negative");
            }
        }
    }

    private void validateModels(JavaSageConfiguration.ModelsConfig models, ValidationResult result) {
        if (models == null) {
            return;
        }

        if (models.getFallbackOrder() != null && models.getFallbackOrder().isEmpty()) {
            result.addWarning("ai.models.fallback-order: empty list - no fallback models configured");
        }
    }

    private void validateAnalysis(JavaSageConfiguration.AnalysisConfig analysis, ValidationResult result) {
        if (analysis == null) {
            result.addError("analysis: section is required");
            return;
        }

        if (analysis.getMaxDepth() < 1) {
            result.addError("analysis.max-depth: must be at least 1");
        } else if (analysis.getMaxDepth() > 100) {
            result.addWarning("analysis.max-depth: very high value (" + analysis.getMaxDepth() +
                    ") may cause performance issues");
        }

        validateParser(analysis.getParser(), result);
    }

    private void validateParser(JavaSageConfiguration.ParserConfig parser, ValidationResult result) {
        if (parser == null) {
            result.addError("analysis.parser: section is required");
            return;
        }

        int javaVersion = parser.getJavaVersion();
        if (javaVersion < MIN_JAVA_VERSION || javaVersion > MAX_JAVA_VERSION) {
            result.addError("analysis.parser.java-version: must be between " +
                    MIN_JAVA_VERSION + " and " + MAX_JAVA_VERSION + ", got " + javaVersion);
        }

        // Validate patterns are valid regex
        if (parser.getIncludePatterns() != null) {
            for (String pattern : parser.getIncludePatterns()) {
                if (!isValidGlobPattern(pattern)) {
                    result.addError("analysis.parser.include-patterns: invalid pattern '" + pattern + "'");
                }
            }
        }

        if (parser.getExcludePatterns() != null) {
            for (String pattern : parser.getExcludePatterns()) {
                if (!isValidGlobPattern(pattern)) {
                    result.addError("analysis.parser.exclude-patterns: invalid pattern '" + pattern + "'");
                }
            }
        }
    }

    private void validateDiagrams(JavaSageConfiguration.DiagramsConfig diagrams, ValidationResult result) {
        if (diagrams == null) {
            return;
        }

        if (diagrams.getOutputDirectory() == null || diagrams.getOutputDirectory().isBlank()) {
            result.addError("diagrams.output-directory: must be specified");
        }

        if (diagrams.getPlantuml() != null) {
            String format = diagrams.getPlantuml().getOutputFormat();
            if (format != null && !VALID_OUTPUT_FORMATS.contains(format.toLowerCase())) {
                result.addError("diagrams.plantuml.output-format: invalid format '" + format +
                        "'. Valid values: " + VALID_OUTPUT_FORMATS);
            }

            int dpi = diagrams.getPlantuml().getDpi();
            if (dpi < 50 || dpi > 600) {
                result.addWarning("diagrams.plantuml.dpi: unusual value (" + dpi +
                        "). Recommended range is 72-300");
            }
        }
    }

    private void validateDocumentation(JavaSageConfiguration.DocumentationConfig docs, ValidationResult result) {
        if (docs == null) {
            return;
        }

        if (docs.getOutputDirectory() == null || docs.getOutputDirectory().isBlank()) {
            result.addError("documentation.output-directory: must be specified");
        }

        if (docs.getFormats() != null) {
            for (String format : docs.getFormats()) {
                if (!VALID_DOC_FORMATS.contains(format.toLowerCase())) {
                    result.addError("documentation.formats: invalid format '" + format +
                            "'. Valid values: " + VALID_DOC_FORMATS);
                }
            }
        }
    }

    private void validateCli(JavaSageConfiguration.CliConfig cli, ValidationResult result) {
        if (cli == null) {
            return;
        }

        String verbosity = cli.getVerbosity();
        if (verbosity != null) {
            Set<String> validVerbosities = Set.of("quiet", "normal", "verbose", "debug");
            if (!validVerbosities.contains(verbosity.toLowerCase())) {
                result.addWarning("cli.verbosity: '" + verbosity +
                        "' is not a recognized value. Valid values: " + validVerbosities);
            }
        }

        String color = cli.getColor();
        if (color != null) {
            Set<String> validColors = Set.of("auto", "always", "never");
            if (!validColors.contains(color.toLowerCase())) {
                result.addWarning("cli.color: '" + color +
                        "' is not a recognized value. Valid values: " + validColors);
            }
        }
    }

    private void validateLogging(JavaSageConfiguration.LoggingConfig logging, ValidationResult result) {
        if (logging == null) {
            return;
        }

        String level = logging.getLevel();
        if (level != null && !VALID_LOG_LEVELS.contains(level.toUpperCase())) {
            result.addError("logging.level: invalid level '" + level +
                    "'. Valid values: " + VALID_LOG_LEVELS);
        }
    }

    private boolean isValidGlobPattern(String pattern) {
        if (pattern == null || pattern.isBlank()) {
            return false;
        }
        // Basic validation - glob patterns with * and ** are valid
        // Try to convert to regex and check validity
        try {
            String regex = pattern
                    .replace(".", "\\.")
                    .replace("**/", ".*")
                    .replace("*", "[^/]*");
            Pattern.compile(regex);
            return true;
        } catch (PatternSyntaxException e) {
            return false;
        }
    }
}
