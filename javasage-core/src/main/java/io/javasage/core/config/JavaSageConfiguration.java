package io.javasage.core.config;

import java.util.List;
import java.util.Map;

/**
 * Main configuration class for JavaSage.
 *
 * <p>This class represents the complete JavaSage configuration
 * loaded from YAML files and command-line arguments.
 *
 * @since 1.0.0
 */
public class JavaSageConfiguration {

    private SecurityConfig security = new SecurityConfig();
    private AIConfig ai = new AIConfig();
    private AnalysisConfig analysis = new AnalysisConfig();
    private DiagramsConfig diagrams = new DiagramsConfig();
    private DocumentationConfig documentation = new DocumentationConfig();
    private CliConfig cli = new CliConfig();
    private LoggingConfig logging = new LoggingConfig();

    public SecurityConfig getSecurity() {
        return security;
    }

    public void setSecurity(SecurityConfig security) {
        this.security = security;
    }

    public AIConfig getAi() {
        return ai;
    }

    public void setAi(AIConfig ai) {
        this.ai = ai;
    }

    public AnalysisConfig getAnalysis() {
        return analysis;
    }

    public void setAnalysis(AnalysisConfig analysis) {
        this.analysis = analysis;
    }

    public DiagramsConfig getDiagrams() {
        return diagrams;
    }

    public void setDiagrams(DiagramsConfig diagrams) {
        this.diagrams = diagrams;
    }

    public DocumentationConfig getDocumentation() {
        return documentation;
    }

    public void setDocumentation(DocumentationConfig documentation) {
        this.documentation = documentation;
    }

    public CliConfig getCli() {
        return cli;
    }

    public void setCli(CliConfig cli) {
        this.cli = cli;
    }

    public LoggingConfig getLogging() {
        return logging;
    }

    public void setLogging(LoggingConfig logging) {
        this.logging = logging;
    }

    /**
     * Security configuration section.
     */
    public static class SecurityConfig {
        private List<String> allowedHosts = List.of("localhost", "127.0.0.1", "::1");
        private boolean allowExternalConnections = false;
        private boolean telemetryEnabled = false;
        private boolean updateCheckEnabled = false;

        public List<String> getAllowedHosts() {
            return allowedHosts;
        }

        public void setAllowedHosts(List<String> allowedHosts) {
            this.allowedHosts = allowedHosts;
        }

        public boolean isAllowExternalConnections() {
            return allowExternalConnections;
        }

        public void setAllowExternalConnections(boolean allowExternalConnections) {
            this.allowExternalConnections = allowExternalConnections;
        }

        public boolean isTelemetryEnabled() {
            return telemetryEnabled;
        }

        public void setTelemetryEnabled(boolean telemetryEnabled) {
            this.telemetryEnabled = telemetryEnabled;
        }

        public boolean isUpdateCheckEnabled() {
            return updateCheckEnabled;
        }

        public void setUpdateCheckEnabled(boolean updateCheckEnabled) {
            this.updateCheckEnabled = updateCheckEnabled;
        }
    }

    /**
     * AI configuration section.
     */
    public static class AIConfig {
        private boolean enabled = true;
        private String provider = "ollama";
        private ModelsConfig models = new ModelsConfig();
        private OllamaConfig ollama = new OllamaConfig();
        private PromptsConfig prompts = new PromptsConfig();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public ModelsConfig getModels() {
            return models;
        }

        public void setModels(ModelsConfig models) {
            this.models = models;
        }

        public OllamaConfig getOllama() {
            return ollama;
        }

        public void setOllama(OllamaConfig ollama) {
            this.ollama = ollama;
        }

        public PromptsConfig getPrompts() {
            return prompts;
        }

        public void setPrompts(PromptsConfig prompts) {
            this.prompts = prompts;
        }
    }

    /**
     * Model selection configuration.
     */
    public static class ModelsConfig {
        private String defaultProfile = "balanced";
        private String defaultModel;
        private boolean autoDetect = false;
        private List<String> fallbackOrder = List.of(
                "qwen2.5-coder:7b",
                "qwen2.5-coder:3b",
                "codellama:7b-instruct"
        );
        private Map<String, ModelProfile> profiles;

        public String getDefaultProfile() {
            return defaultProfile;
        }

        public void setDefaultProfile(String defaultProfile) {
            this.defaultProfile = defaultProfile;
        }

        public String getDefaultModel() {
            return defaultModel;
        }

        public void setDefaultModel(String defaultModel) {
            this.defaultModel = defaultModel;
        }

        public boolean isAutoDetect() {
            return autoDetect;
        }

        public void setAutoDetect(boolean autoDetect) {
            this.autoDetect = autoDetect;
        }

        public List<String> getFallbackOrder() {
            return fallbackOrder;
        }

        public void setFallbackOrder(List<String> fallbackOrder) {
            this.fallbackOrder = fallbackOrder;
        }

        public Map<String, ModelProfile> getProfiles() {
            return profiles;
        }

        public void setProfiles(Map<String, ModelProfile> profiles) {
            this.profiles = profiles;
        }

        /**
         * Gets the effective model name to use.
         *
         * @return the model name from defaultModel or profile
         */
        public String getEffectiveModel() {
            if (defaultModel != null && !defaultModel.isEmpty()) {
                return defaultModel;
            }
            return getModelForProfile(defaultProfile);
        }

        /**
         * Gets the model name for a given profile.
         *
         * @param profileName the profile name
         * @return the model name for the profile
         */
        public String getModelForProfile(String profileName) {
            return switch (profileName) {
                case "lightweight" -> "qwen2.5-coder:3b";
                case "balanced" -> "qwen2.5-coder:7b";
                case "high-quality" -> "qwen2.5-coder:14b";
                case "high-end" -> "qwen3-coder:30b";
                case "maximum" -> "qwen2.5-coder:32b";
                default -> "qwen2.5-coder:7b";
            };
        }
    }

    /**
     * Model profile configuration.
     */
    public static class ModelProfile {
        private String model;
        private String description;
        private int minVramGb;
        private int minRamGb;
        private ModelParameters parameters;

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public int getMinVramGb() {
            return minVramGb;
        }

        public void setMinVramGb(int minVramGb) {
            this.minVramGb = minVramGb;
        }

        public int getMinRamGb() {
            return minRamGb;
        }

        public void setMinRamGb(int minRamGb) {
            this.minRamGb = minRamGb;
        }

        public ModelParameters getParameters() {
            return parameters;
        }

        public void setParameters(ModelParameters parameters) {
            this.parameters = parameters;
        }
    }

    /**
     * Model parameters for generation.
     */
    public static class ModelParameters {
        private double temperature = 0.1;
        private double topP = 0.9;
        private int topK = 40;
        private int numPredict = 2048;
        private int numCtx = 8192;

        public double getTemperature() {
            return temperature;
        }

        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }

        public double getTopP() {
            return topP;
        }

        public void setTopP(double topP) {
            this.topP = topP;
        }

        public int getTopK() {
            return topK;
        }

        public void setTopK(int topK) {
            this.topK = topK;
        }

        public int getNumPredict() {
            return numPredict;
        }

        public void setNumPredict(int numPredict) {
            this.numPredict = numPredict;
        }

        public int getNumCtx() {
            return numCtx;
        }

        public void setNumCtx(int numCtx) {
            this.numCtx = numCtx;
        }
    }

    /**
     * Ollama connection configuration.
     */
    public static class OllamaConfig {
        private String endpoint = "http://localhost:11434";
        private int connectionTimeoutSeconds = 30;
        private int readTimeoutSeconds = 300;
        private RetryConfig retry = new RetryConfig();

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public int getConnectionTimeoutSeconds() {
            return connectionTimeoutSeconds;
        }

        public void setConnectionTimeoutSeconds(int connectionTimeoutSeconds) {
            this.connectionTimeoutSeconds = connectionTimeoutSeconds;
        }

        public int getReadTimeoutSeconds() {
            return readTimeoutSeconds;
        }

        public void setReadTimeoutSeconds(int readTimeoutSeconds) {
            this.readTimeoutSeconds = readTimeoutSeconds;
        }

        public RetryConfig getRetry() {
            return retry;
        }

        public void setRetry(RetryConfig retry) {
            this.retry = retry;
        }
    }

    /**
     * Retry configuration for API calls.
     */
    public static class RetryConfig {
        private int maxAttempts = 3;
        private int backoffSeconds = 2;

        public int getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public int getBackoffSeconds() {
            return backoffSeconds;
        }

        public void setBackoffSeconds(int backoffSeconds) {
            this.backoffSeconds = backoffSeconds;
        }
    }

    /**
     * Prompts configuration.
     */
    public static class PromptsConfig {
        private String templateDirectory = "prompts";

        public String getTemplateDirectory() {
            return templateDirectory;
        }

        public void setTemplateDirectory(String templateDirectory) {
            this.templateDirectory = templateDirectory;
        }
    }

    /**
     * Analysis configuration section.
     */
    public static class AnalysisConfig {
        private ParserConfig parser = new ParserConfig();
        private int maxDepth = 10;

        public ParserConfig getParser() {
            return parser;
        }

        public void setParser(ParserConfig parser) {
            this.parser = parser;
        }

        public int getMaxDepth() {
            return maxDepth;
        }

        public void setMaxDepth(int maxDepth) {
            this.maxDepth = maxDepth;
        }
    }

    /**
     * Parser configuration.
     */
    public static class ParserConfig {
        private int javaVersion = 21;
        private List<String> includePatterns = List.of("**/*.java");
        private List<String> excludePatterns = List.of(
                "**/test/**",
                "**/tests/**",
                "**/target/**",
                "**/build/**"
        );

        public int getJavaVersion() {
            return javaVersion;
        }

        public void setJavaVersion(int javaVersion) {
            this.javaVersion = javaVersion;
        }

        public List<String> getIncludePatterns() {
            return includePatterns;
        }

        public void setIncludePatterns(List<String> includePatterns) {
            this.includePatterns = includePatterns;
        }

        public List<String> getExcludePatterns() {
            return excludePatterns;
        }

        public void setExcludePatterns(List<String> excludePatterns) {
            this.excludePatterns = excludePatterns;
        }
    }

    /**
     * Diagrams configuration section.
     */
    public static class DiagramsConfig {
        private boolean enabled = true;
        private String outputDirectory = "diagrams";
        private PlantUmlConfig plantuml = new PlantUmlConfig();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getOutputDirectory() {
            return outputDirectory;
        }

        public void setOutputDirectory(String outputDirectory) {
            this.outputDirectory = outputDirectory;
        }

        public PlantUmlConfig getPlantuml() {
            return plantuml;
        }

        public void setPlantuml(PlantUmlConfig plantuml) {
            this.plantuml = plantuml;
        }
    }

    /**
     * PlantUML configuration.
     */
    public static class PlantUmlConfig {
        private boolean enabled = true;
        private String outputFormat = "png";
        private int dpi = 150;
        private boolean includeFields = true;
        private boolean includeMethods = true;
        private boolean includePrivate = false;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getOutputFormat() {
            return outputFormat;
        }

        public void setOutputFormat(String outputFormat) {
            this.outputFormat = outputFormat;
        }

        public int getDpi() {
            return dpi;
        }

        public void setDpi(int dpi) {
            this.dpi = dpi;
        }

        public boolean isIncludeFields() {
            return includeFields;
        }

        public void setIncludeFields(boolean includeFields) {
            this.includeFields = includeFields;
        }

        public boolean isIncludeMethods() {
            return includeMethods;
        }

        public void setIncludeMethods(boolean includeMethods) {
            this.includeMethods = includeMethods;
        }

        public boolean isIncludePrivate() {
            return includePrivate;
        }

        public void setIncludePrivate(boolean includePrivate) {
            this.includePrivate = includePrivate;
        }
    }

    /**
     * Documentation configuration section.
     */
    public static class DocumentationConfig {
        private String outputDirectory = "docs";
        private List<String> formats = List.of("markdown", "html");

        public String getOutputDirectory() {
            return outputDirectory;
        }

        public void setOutputDirectory(String outputDirectory) {
            this.outputDirectory = outputDirectory;
        }

        public List<String> getFormats() {
            return formats;
        }

        public void setFormats(List<String> formats) {
            this.formats = formats;
        }
    }

    /**
     * CLI configuration section.
     */
    public static class CliConfig {
        private String verbosity = "normal";
        private boolean showProgress = true;
        private String color = "auto";

        public String getVerbosity() {
            return verbosity;
        }

        public void setVerbosity(String verbosity) {
            this.verbosity = verbosity;
        }

        public boolean isShowProgress() {
            return showProgress;
        }

        public void setShowProgress(boolean showProgress) {
            this.showProgress = showProgress;
        }

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }
    }

    /**
     * Logging configuration section.
     */
    public static class LoggingConfig {
        private String level = "INFO";

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }
    }
}
