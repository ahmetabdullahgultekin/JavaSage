package io.javasage.cli.command;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.DiagramType;
import io.javasage.core.parser.JavaSourceParser;
import io.javasage.diagram.plantuml.PlantUmlGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.concurrent.Callable;

/**
 * Command to generate UML diagrams from Java source code.
 *
 * @since 1.0.0
 */
@Command(
        name = "diagram",
        description = "Generate UML diagrams from Java source code",
        mixinStandardHelpOptions = true
)
public class DiagramCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(DiagramCommand.class);

    @Parameters(index = "0", description = "Path to source code directory or file")
    private Path sourcePath;

    @Option(names = {"-o", "--output"}, description = "Output directory", defaultValue = "./diagrams")
    private Path outputPath;

    @Option(names = {"-t", "--type"}, description = "Diagram type (class, package, dependency)")
    private String diagramType;

    @Option(names = {"-f", "--format"}, description = "Output format (png, svg)", defaultValue = "png")
    private String format;

    @Option(names = {"--include-fields"}, description = "Include fields in diagrams", defaultValue = "true")
    private boolean includeFields;

    @Option(names = {"--include-methods"}, description = "Include methods in diagrams", defaultValue = "true")
    private boolean includeMethods;

    @Option(names = {"--include-private"}, description = "Include private members")
    private boolean includePrivate;

    @Option(names = {"-v", "--verbose"}, description = "Verbose output")
    private boolean verbose;

    @Override
    public Integer call() {
        System.out.println("JavaSage - Generating diagrams...");
        System.out.println("Source: " + sourcePath);
        System.out.println("Output: " + outputPath);
        System.out.println("Format: " + format);

        try {
            // Analyze source code
            System.out.println("\nParsing source code...");
            JavaSourceParser parser = new JavaSourceParser();
            AnalysisResult result = parser.analyze(sourcePath);

            System.out.println("Found " + result.getProject().getTotalClassCount() + " classes");

            // Create diagram generator
            PlantUmlGenerator generator = new PlantUmlGenerator(
                    includeFields,
                    includeMethods,
                    includePrivate,
                    format
            );

            // Generate diagrams
            System.out.println("\nGenerating diagrams...");
            if (diagramType != null) {
                DiagramType type = DiagramType.fromShortName(diagramType);
                generator.generate(result, type, outputPath);
                System.out.println("Generated " + type.getDisplayName());
            } else {
                generator.generate(result, outputPath);
                System.out.println("Generated all diagram types");
            }

            System.out.println("\nDiagrams saved to: " + outputPath);
            return 0;

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            log.error("Diagram generation failed", e);
            return 1;
        }
    }
}
