package io.javasage.cli.command;

import io.javasage.ai.client.OllamaClient;
import io.javasage.core.config.ConfigurationLoader;
import io.javasage.core.config.JavaSageConfiguration;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * Command to manage JavaSage configuration.
 *
 * @since 1.0.0
 */
@Command(
        name = "config",
        description = "Manage JavaSage configuration",
        mixinStandardHelpOptions = true
)
public class ConfigCommand implements Callable<Integer> {

    @Option(names = {"--init"}, description = "Generate default configuration file")
    private boolean init;

    @Option(names = {"--show"}, description = "Show current configuration")
    private boolean show;

    @Option(names = {"--validate"}, description = "Validate configuration file")
    private Path validatePath;

    @Option(names = {"--list-profiles"}, description = "List available model profiles")
    private boolean listProfiles;

    @Option(names = {"--detect-models"}, description = "Detect installed Ollama models")
    private boolean detectModels;

    @Option(names = {"-c", "--config"}, description = "Configuration file path")
    private Path configPath;

    @Override
    public Integer call() {
        try {
            if (init) {
                return generateDefaultConfig();
            }

            if (show) {
                return showConfiguration();
            }

            if (validatePath != null) {
                return validateConfiguration();
            }

            if (listProfiles) {
                return listModelProfiles();
            }

            if (detectModels) {
                return detectOllamaModels();
            }

            // Default: show help
            System.out.println("JavaSage Configuration");
            System.out.println("=".repeat(40));
            System.out.println();
            System.out.println("Options:");
            System.out.println("  --init           Generate default config file");
            System.out.println("  --show           Show current configuration");
            System.out.println("  --validate PATH  Validate a config file");
            System.out.println("  --list-profiles  List model profiles");
            System.out.println("  --detect-models  Detect Ollama models");
            System.out.println();
            System.out.println("Config file locations (priority order):");
            System.out.println("  1. ./javasage.yaml (current directory)");
            System.out.println("  2. ~/.javasage/config.yaml (user home)");
            System.out.println("  3. Built-in defaults");

            return 0;

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }

    private Integer generateDefaultConfig() {
        Path outputPath = Path.of("javasage.yaml");
        ConfigurationLoader loader = new ConfigurationLoader();
        loader.generateDefaultConfig(outputPath);
        System.out.println("Generated default configuration: " + outputPath.toAbsolutePath());
        return 0;
    }

    private Integer showConfiguration() {
        ConfigurationLoader loader = new ConfigurationLoader();
        JavaSageConfiguration config = loader.load(Optional.ofNullable(configPath));

        System.out.println("JavaSage Configuration");
        System.out.println("=".repeat(40));
        System.out.println();
        System.out.println("AI Settings:");
        System.out.println("  Enabled: " + config.getAi().isEnabled());
        System.out.println("  Provider: " + config.getAi().getProvider());
        System.out.println("  Model Profile: " + config.getAi().getModels().getDefaultProfile());
        System.out.println("  Effective Model: " + config.getAi().getModels().getEffectiveModel());
        System.out.println("  Ollama Endpoint: " + config.getAi().getOllama().getEndpoint());
        System.out.println();
        System.out.println("Analysis Settings:");
        System.out.println("  Java Version: " + config.getAnalysis().getParser().getJavaVersion());
        System.out.println("  Max Depth: " + config.getAnalysis().getMaxDepth());
        System.out.println();
        System.out.println("Security Settings:");
        System.out.println("  External Connections: " + config.getSecurity().isAllowExternalConnections());
        System.out.println("  Allowed Hosts: " + String.join(", ", config.getSecurity().getAllowedHosts()));

        return 0;
    }

    private Integer validateConfiguration() {
        ConfigurationLoader loader = new ConfigurationLoader();

        System.out.println("Validating: " + validatePath);
        try {
            JavaSageConfiguration config = loader.load(validatePath);
            loader.validate(config);
            System.out.println("Configuration is valid.");
            return 0;
        } catch (Exception e) {
            System.err.println("Validation failed: " + e.getMessage());
            return 1;
        }
    }

    private Integer listModelProfiles() {
        System.out.println("Available Model Profiles");
        System.out.println("=".repeat(50));
        System.out.println();
        System.out.println("Profile        | Model             | VRAM   | Quality");
        System.out.println("---------------|-------------------|--------|--------");
        System.out.println("lightweight    | qwen2.5-coder:3b  | ~3 GB  | ***");
        System.out.println("balanced       | qwen2.5-coder:7b  | ~6 GB  | **** (default)");
        System.out.println("high-quality   | qwen2.5-coder:14b | ~12 GB | *****");
        System.out.println("high-end       | qwen3-coder:30b   | ~18 GB | ***** (MoE)");
        System.out.println("maximum        | qwen2.5-coder:32b | ~24 GB | *****+");
        System.out.println();
        System.out.println("Usage: javasage analyze --model-profile balanced <source>");
        System.out.println("       javasage analyze --model qwen2.5-coder:7b <source>");

        return 0;
    }

    private Integer detectOllamaModels() {
        ConfigurationLoader loader = new ConfigurationLoader();
        JavaSageConfiguration config = loader.load(Optional.ofNullable(configPath));

        String endpoint = config.getAi().getOllama().getEndpoint();
        System.out.println("Checking Ollama at: " + endpoint);
        System.out.println();

        OllamaClient client = new OllamaClient(endpoint);

        if (!client.isAvailable()) {
            System.out.println("Ollama is not available at " + endpoint);
            System.out.println();
            System.out.println("To install Ollama:");
            System.out.println("  curl -fsSL https://ollama.com/install.sh | sh");
            System.out.println();
            System.out.println("To start Ollama:");
            System.out.println("  ollama serve");
            return 1;
        }

        System.out.println("Ollama is running!");
        System.out.println();

        List<String> models = client.listModels();

        if (models.isEmpty()) {
            System.out.println("No models installed.");
            System.out.println();
            System.out.println("To install the recommended model:");
            System.out.println("  ollama pull qwen2.5-coder:7b");
        } else {
            System.out.println("Installed models:");
            for (String model : models) {
                String marker = "";
                if (model.contains("qwen2.5-coder")) {
                    marker = " (recommended)";
                }
                System.out.println("  - " + model + marker);
            }
        }

        return 0;
    }
}
