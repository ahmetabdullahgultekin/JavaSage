package io.javasage.core.config;

import io.javasage.api.exception.ConfigurationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link ConfigurationValidator}.
 */
class ConfigurationValidatorTest {

    private ConfigurationValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ConfigurationValidator();
    }

    @Test
    @DisplayName("Should validate default configuration")
    void shouldValidateDefaultConfiguration() {
        JavaSageConfiguration config = new JavaSageConfiguration();

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.isValid()).isTrue();
        assertThat(result.hasErrors()).isFalse();
    }

    @Test
    @DisplayName("Should reject null configuration")
    void shouldRejectNullConfiguration() {
        ConfigurationValidator.ValidationResult result = validator.validate(null);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("Configuration cannot be null");
    }

    @Test
    @DisplayName("Should throw on invalid configuration with validateOrThrow")
    void shouldThrowOnInvalidConfiguration() {
        assertThatThrownBy(() -> validator.validateOrThrow(null))
                .isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("Configuration cannot be null");
    }

    @Test
    @DisplayName("Should validate Java version range")
    void shouldValidateJavaVersionRange() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAnalysis().getParser().setJavaVersion(7);

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("java-version") && e.contains("8") && e.contains("23")))
                .isTrue();
    }

    @Test
    @DisplayName("Should accept valid Java version")
    void shouldAcceptValidJavaVersion() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAnalysis().getParser().setJavaVersion(21);

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("java-version")))
                .isFalse();
    }

    @Test
    @DisplayName("Should validate Ollama endpoint URL")
    void shouldValidateOllamaEndpointUrl() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAi().getOllama().setEndpoint("not-a-valid-url");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("endpoint") && e.contains("invalid URL")))
                .isTrue();
    }

    @Test
    @DisplayName("Should accept valid HTTP endpoint")
    void shouldAcceptValidHttpEndpoint() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAi().getOllama().setEndpoint("http://localhost:11434");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("endpoint")))
                .isFalse();
    }

    @Test
    @DisplayName("Should accept valid HTTPS endpoint")
    void shouldAcceptValidHttpsEndpoint() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAi().getOllama().setEndpoint("https://api.example.com:8080");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("endpoint") && e.contains("protocol")))
                .isFalse();
    }

    @Test
    @DisplayName("Should reject FTP protocol")
    void shouldRejectFtpProtocol() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAi().getOllama().setEndpoint("ftp://server.com/ollama");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("http or https")))
                .isTrue();
    }

    @Test
    @DisplayName("Should validate timeout values")
    void shouldValidateTimeoutValues() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAi().getOllama().setConnectionTimeoutSeconds(-1);
        config.getAi().getOllama().setReadTimeoutSeconds(0);

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("connection-timeout-seconds") && e.contains("positive")))
                .isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("read-timeout-seconds") && e.contains("positive")))
                .isTrue();
    }

    @Test
    @DisplayName("Should warn on high timeout values")
    void shouldWarnOnHighTimeoutValues() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAi().getOllama().setConnectionTimeoutSeconds(500);

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasWarnings()).isTrue();
        assertThat(result.getWarnings().stream()
                .anyMatch(w -> w.contains("connection-timeout-seconds") && w.contains("high")))
                .isTrue();
    }

    @Test
    @DisplayName("Should validate output format")
    void shouldValidateOutputFormat() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getDiagrams().getPlantuml().setOutputFormat("invalid");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("output-format") && e.contains("png")))
                .isTrue();
    }

    @Test
    @DisplayName("Should accept valid output formats")
    void shouldAcceptValidOutputFormats() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getDiagrams().getPlantuml().setOutputFormat("svg");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("output-format")))
                .isFalse();
    }

    @Test
    @DisplayName("Should validate documentation formats")
    void shouldValidateDocumentationFormats() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getDocumentation().setFormats(List.of("markdown", "invalid"));

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("formats") && e.contains("invalid")))
                .isTrue();
    }

    @Test
    @DisplayName("Should validate logging level")
    void shouldValidateLoggingLevel() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getLogging().setLevel("INVALID");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("logging.level")))
                .isTrue();
    }

    @Test
    @DisplayName("Should accept valid logging levels")
    void shouldAcceptValidLoggingLevels() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getLogging().setLevel("DEBUG");

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("logging.level")))
                .isFalse();
    }

    @Test
    @DisplayName("Should validate analysis max depth")
    void shouldValidateAnalysisMaxDepth() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAnalysis().setMaxDepth(0);

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasErrors()).isTrue();
        assertThat(result.getErrors().stream()
                .anyMatch(e -> e.contains("max-depth")))
                .isTrue();
    }

    @Test
    @DisplayName("Should warn on external connections enabled")
    void shouldWarnOnExternalConnectionsEnabled() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getSecurity().setAllowExternalConnections(true);

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        assertThat(result.hasWarnings()).isTrue();
        assertThat(result.getWarnings().stream()
                .anyMatch(w -> w.contains("allow-external-connections")))
                .isTrue();
    }

    @Test
    @DisplayName("Should format validation result as string")
    void shouldFormatValidationResultAsString() {
        JavaSageConfiguration config = new JavaSageConfiguration();
        config.getAnalysis().getParser().setJavaVersion(1);

        ConfigurationValidator.ValidationResult result = validator.validate(config);

        String str = result.toString();
        assertThat(str).contains("Errors:");
        assertThat(str).contains("java-version");
    }
}
