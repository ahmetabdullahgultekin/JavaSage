package io.javasage.cli.validation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validates CLI input parameters.
 *
 * <p>Provides validation for file paths, URLs, model names, and other inputs.
 *
 * @since 1.0.0
 */
public class InputValidator {

    private static final Set<String> VALID_OUTPUT_FORMATS = Set.of(
            "markdown", "md", "html", "json"
    );

    private static final Set<String> VALID_DIAGRAM_TYPES = Set.of(
            "class", "package", "sequence", "flowchart", "all"
    );

    private static final Set<String> VALID_DIAGRAM_FORMATS = Set.of(
            "plantuml", "puml", "mermaid", "mmd", "png", "svg"
    );

    private static final Pattern MODEL_NAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9][a-zA-Z0-9._-]*(?::[a-zA-Z0-9._-]+)?$"
    );

    private static final Pattern URL_PATTERN = Pattern.compile(
            "^https?://[a-zA-Z0-9.-]+(?::\\d+)?(?:/.*)?$"
    );

    /**
     * Validates a source path.
     *
     * @param path the path to validate
     * @return validation result
     */
    public ValidationResult validateSourcePath(Path path) {
        if (path == null) {
            return ValidationResult.error("Source path is required");
        }

        if (!Files.exists(path)) {
            return ValidationResult.error("Source path does not exist: " + path);
        }

        if (Files.isDirectory(path)) {
            // Check if directory contains Java files
            try (var stream = Files.walk(path)) {
                boolean hasJavaFiles = stream.anyMatch(p -> p.toString().endsWith(".java"));
                if (!hasJavaFiles) {
                    return ValidationResult.warning("No Java files found in: " + path);
                }
            } catch (Exception e) {
                return ValidationResult.error("Cannot read directory: " + e.getMessage());
            }
        } else if (!path.toString().endsWith(".java")) {
            return ValidationResult.error("Not a Java file: " + path);
        }

        return ValidationResult.ok();
    }

    /**
     * Validates an output path.
     *
     * @param path the path to validate
     * @return validation result
     */
    public ValidationResult validateOutputPath(Path path) {
        if (path == null) {
            return ValidationResult.error("Output path is required");
        }

        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (Exception e) {
                return ValidationResult.error("Cannot create output directory: " + e.getMessage());
            }
        }

        if (Files.exists(path) && !Files.isWritable(path)) {
            return ValidationResult.error("Output path is not writable: " + path);
        }

        return ValidationResult.ok();
    }

    /**
     * Validates an output format.
     *
     * @param format the format to validate
     * @return validation result
     */
    public ValidationResult validateOutputFormat(String format) {
        if (format == null || format.isEmpty()) {
            return ValidationResult.error("Output format is required");
        }

        if (!VALID_OUTPUT_FORMATS.contains(format.toLowerCase())) {
            return ValidationResult.error("Invalid output format: " + format +
                    ". Valid formats: " + VALID_OUTPUT_FORMATS);
        }

        return ValidationResult.ok();
    }

    /**
     * Validates a diagram type.
     *
     * @param type the type to validate
     * @return validation result
     */
    public ValidationResult validateDiagramType(String type) {
        if (type == null || type.isEmpty()) {
            return ValidationResult.error("Diagram type is required");
        }

        if (!VALID_DIAGRAM_TYPES.contains(type.toLowerCase())) {
            return ValidationResult.error("Invalid diagram type: " + type +
                    ". Valid types: " + VALID_DIAGRAM_TYPES);
        }

        return ValidationResult.ok();
    }

    /**
     * Validates a diagram format.
     *
     * @param format the format to validate
     * @return validation result
     */
    public ValidationResult validateDiagramFormat(String format) {
        if (format == null || format.isEmpty()) {
            return ValidationResult.error("Diagram format is required");
        }

        if (!VALID_DIAGRAM_FORMATS.contains(format.toLowerCase())) {
            return ValidationResult.error("Invalid diagram format: " + format +
                    ". Valid formats: " + VALID_DIAGRAM_FORMATS);
        }

        return ValidationResult.ok();
    }

    /**
     * Validates a model name.
     *
     * @param model the model name to validate
     * @return validation result
     */
    public ValidationResult validateModelName(String model) {
        if (model == null || model.isEmpty()) {
            return ValidationResult.error("Model name is required");
        }

        if (!MODEL_NAME_PATTERN.matcher(model).matches()) {
            return ValidationResult.error("Invalid model name format: " + model +
                    ". Expected format: name or name:tag");
        }

        return ValidationResult.ok();
    }

    /**
     * Validates an endpoint URL.
     *
     * @param url the URL to validate
     * @return validation result
     */
    public ValidationResult validateEndpoint(String url) {
        if (url == null || url.isEmpty()) {
            return ValidationResult.error("Endpoint URL is required");
        }

        if (!URL_PATTERN.matcher(url).matches()) {
            return ValidationResult.error("Invalid endpoint URL: " + url +
                    ". Expected format: http(s)://host:port");
        }

        return ValidationResult.ok();
    }

    /**
     * Validates a configuration file.
     *
     * @param path the config file path
     * @return validation result
     */
    public ValidationResult validateConfigFile(Path path) {
        if (path == null) {
            return ValidationResult.ok(); // Config is optional
        }

        if (!Files.exists(path)) {
            return ValidationResult.error("Configuration file not found: " + path);
        }

        if (!Files.isReadable(path)) {
            return ValidationResult.error("Configuration file is not readable: " + path);
        }

        String fileName = path.getFileName().toString();
        if (!fileName.endsWith(".yaml") && !fileName.endsWith(".yml")) {
            return ValidationResult.warning("Configuration file should be YAML: " + path);
        }

        return ValidationResult.ok();
    }

    /**
     * Result of validation.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final Severity severity;

        public enum Severity {
            OK, WARNING, ERROR
        }

        private ValidationResult(boolean valid, String message, Severity severity) {
            this.valid = valid;
            this.message = message;
            this.severity = severity;
        }

        public static ValidationResult ok() {
            return new ValidationResult(true, null, Severity.OK);
        }

        public static ValidationResult warning(String message) {
            return new ValidationResult(true, message, Severity.WARNING);
        }

        public static ValidationResult error(String message) {
            return new ValidationResult(false, message, Severity.ERROR);
        }

        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
        public Severity getSeverity() { return severity; }
        public boolean hasWarning() { return severity == Severity.WARNING; }
        public boolean hasError() { return severity == Severity.ERROR; }

        @Override
        public String toString() {
            return severity + (message != null ? ": " + message : "");
        }
    }

    /**
     * Validates multiple inputs and collects all errors.
     *
     * @return a validation collector
     */
    public static ValidationCollector collect() {
        return new ValidationCollector();
    }

    /**
     * Collector for multiple validation results.
     */
    public static class ValidationCollector {
        private final List<ValidationResult> results = new ArrayList<>();

        public ValidationCollector add(ValidationResult result) {
            if (result.severity != ValidationResult.Severity.OK) {
                results.add(result);
            }
            return this;
        }

        public boolean hasErrors() {
            return results.stream().anyMatch(r -> r.severity == ValidationResult.Severity.ERROR);
        }

        public boolean hasWarnings() {
            return results.stream().anyMatch(r -> r.severity == ValidationResult.Severity.WARNING);
        }

        public List<String> getErrors() {
            return results.stream()
                    .filter(r -> r.severity == ValidationResult.Severity.ERROR)
                    .map(ValidationResult::getMessage)
                    .toList();
        }

        public List<String> getWarnings() {
            return results.stream()
                    .filter(r -> r.severity == ValidationResult.Severity.WARNING)
                    .map(ValidationResult::getMessage)
                    .toList();
        }

        public void throwIfErrors() {
            if (hasErrors()) {
                throw new IllegalArgumentException(String.join("; ", getErrors()));
            }
        }
    }
}
