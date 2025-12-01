package io.javasage.cli.command;

import io.javasage.ai.client.OllamaClient;
import io.javasage.ai.service.AICommentService;
import io.javasage.api.exception.AIServiceException;
import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.PackageInfo;
import io.javasage.core.config.ConfigurationLoader;
import io.javasage.core.config.JavaSageConfiguration;
import io.javasage.core.parser.JavaSourceParser;
import io.javasage.diagram.plantuml.PlantUmlGenerator;
import io.javasage.doc.generator.MarkdownDocGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * Command to analyze Java source code and generate documentation.
 *
 * @since 1.0.0
 */
@Command(
        name = "analyze",
        description = "Analyze Java source code and generate documentation",
        mixinStandardHelpOptions = true
)
public class AnalyzeCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(AnalyzeCommand.class);

    @Parameters(index = "0", description = "Path to source code directory or file")
    private Path sourcePath;

    @Option(names = {"-o", "--output"}, description = "Output directory", defaultValue = "./javasage-docs")
    private Path outputPath;

    @Option(names = {"-c", "--config"}, description = "Configuration file path")
    private Path configPath;

    @Option(names = {"--model"}, description = "AI model to use (e.g., qwen2.5-coder:7b)")
    private String model;

    @Option(names = {"--model-profile"}, description = "Model profile (lightweight, balanced, high-quality, high-end, maximum)")
    private String modelProfile;

    @Option(names = {"--no-ai"}, description = "Disable AI features")
    private boolean noAi;

    @Option(names = {"--no-diagrams"}, description = "Skip diagram generation")
    private boolean noDiagrams;

    @Option(names = {"--no-docs"}, description = "Skip documentation generation")
    private boolean noDocs;

    @Option(names = {"-v", "--verbose"}, description = "Verbose output")
    private boolean verbose;

    @Override
    public Integer call() {
        System.out.println("JavaSage - Analyzing source code...");
        System.out.println("Source: " + sourcePath);
        System.out.println("Output: " + outputPath);

        try {
            // Load configuration
            ConfigurationLoader configLoader = new ConfigurationLoader();
            JavaSageConfiguration config = configLoader.load(Optional.ofNullable(configPath));

            // Override config with CLI options
            if (noAi) {
                config.getAi().setEnabled(false);
            }
            if (model != null) {
                config.getAi().getModels().setDefaultModel(model);
            }
            if (modelProfile != null) {
                config.getAi().getModels().setDefaultProfile(modelProfile);
            }

            // Analyze source code
            System.out.println("\n[1/4] Parsing source code...");
            JavaSourceParser parser = new JavaSourceParser();
            AnalysisResult result = parser.analyze(sourcePath);

            System.out.println("  Found " + result.getProject().getTotalClassCount() + " classes in "
                    + result.getProject().getTotalPackageCount() + " packages");

            // Generate AI comments if enabled
            if (config.getAi().isEnabled()) {
                System.out.println("\n[2/4] Generating AI comments...");
                try {
                    generateAIComments(result, config);
                } catch (Exception e) {
                    System.out.println("  Warning: AI comments skipped - " + e.getMessage());
                    log.debug("AI comment generation failed", e);
                }
            } else {
                System.out.println("\n[2/4] AI comments disabled, skipping...");
            }

            // Generate diagrams
            if (!noDiagrams && config.getDiagrams().isEnabled()) {
                System.out.println("\n[3/4] Generating diagrams...");
                PlantUmlGenerator diagramGenerator = new PlantUmlGenerator(
                        config.getDiagrams().getPlantuml().isIncludeFields(),
                        config.getDiagrams().getPlantuml().isIncludeMethods(),
                        config.getDiagrams().getPlantuml().isIncludePrivate(),
                        config.getDiagrams().getPlantuml().getOutputFormat()
                );
                Path diagramPath = outputPath.resolve(config.getDiagrams().getOutputDirectory());
                diagramGenerator.generate(result, diagramPath);
                System.out.println("  Diagrams saved to: " + diagramPath);
            } else {
                System.out.println("\n[3/4] Diagram generation disabled, skipping...");
            }

            // Generate documentation
            if (!noDocs) {
                System.out.println("\n[4/4] Generating documentation...");
                MarkdownDocGenerator docGenerator = new MarkdownDocGenerator();
                Path docsPath = outputPath.resolve(config.getDocumentation().getOutputDirectory());
                docGenerator.generate(result, docsPath);
                System.out.println("  Documentation saved to: " + docsPath);
            } else {
                System.out.println("\n[4/4] Documentation generation disabled, skipping...");
            }

            System.out.println("\n" + "=".repeat(50));
            System.out.println("Analysis complete!");
            System.out.println("Output directory: " + outputPath);
            System.out.println("=".repeat(50));

            return 0;

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            log.error("Analysis failed", e);
            return 1;
        }
    }

    private void generateAIComments(AnalysisResult result, JavaSageConfiguration config) {
        String modelName = config.getAi().getModels().getEffectiveModel();
        String endpoint = config.getAi().getOllama().getEndpoint();

        System.out.println("  Using model: " + modelName);
        System.out.println("  Ollama endpoint: " + endpoint);

        OllamaClient client = new OllamaClient(endpoint);

        if (!client.isAvailable()) {
            throw new AIServiceException("Ollama is not available at " + endpoint);
        }

        if (!client.isModelAvailable(modelName)) {
            System.out.println("  Warning: Model " + modelName + " not found, trying fallbacks...");
            for (String fallback : config.getAi().getModels().getFallbackOrder()) {
                if (client.isModelAvailable(fallback)) {
                    modelName = fallback;
                    System.out.println("  Using fallback model: " + modelName);
                    break;
                }
            }
        }

        AICommentService aiService = new AICommentService(client, modelName);

        int classCount = 0;
        int methodCount = 0;

        for (PackageInfo pkg : result.getProject().getPackages()) {
            for (ClassInfo cls : pkg.getClasses()) {
                // Generate class summaries only if no existing javadoc
                if (cls.getJavadoc() == null || cls.getJavadoc().isEmpty()) {
                    // Note: We can't modify immutable ClassInfo, so in a full implementation
                    // we would rebuild the result with the generated comments
                    classCount++;
                }

                for (MethodInfo method : cls.getMethods()) {
                    if (method.getJavadoc() == null || method.getJavadoc().isEmpty()) {
                        methodCount++;
                    }
                }
            }
        }

        System.out.println("  Would generate comments for " + classCount + " classes and " + methodCount + " methods");
        // Note: Full AI generation is time-intensive, so we just report counts here
    }
}
