package io.javasage.cli.command;

import io.javasage.api.model.AnalysisResult;
import io.javasage.core.parser.JavaSourceParser;
import io.javasage.doc.generator.MarkdownDocGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.concurrent.Callable;

/**
 * Command to generate documentation from Java source code.
 *
 * @since 1.0.0
 */
@Command(
        name = "doc",
        description = "Generate documentation from Java source code",
        mixinStandardHelpOptions = true
)
public class DocCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(DocCommand.class);

    @Parameters(index = "0", description = "Path to source code directory or file")
    private Path sourcePath;

    @Option(names = {"-o", "--output"}, description = "Output directory", defaultValue = "./docs")
    private Path outputPath;

    @Option(names = {"-f", "--format"}, description = "Output format (markdown, html)", defaultValue = "markdown")
    private String format;

    @Option(names = {"--no-toc"}, description = "Disable table of contents")
    private boolean noToc;

    @Option(names = {"--no-metrics"}, description = "Disable metrics section")
    private boolean noMetrics;

    @Option(names = {"-v", "--verbose"}, description = "Verbose output")
    private boolean verbose;

    @Override
    public Integer call() {
        System.out.println("JavaSage - Generating documentation...");
        System.out.println("Source: " + sourcePath);
        System.out.println("Output: " + outputPath);
        System.out.println("Format: " + format);

        try {
            // Analyze source code
            System.out.println("\nParsing source code...");
            JavaSourceParser parser = new JavaSourceParser();
            AnalysisResult result = parser.analyze(sourcePath);

            System.out.println("Found " + result.getProject().getTotalClassCount() + " classes in "
                    + result.getProject().getTotalPackageCount() + " packages");

            // Generate documentation
            System.out.println("\nGenerating documentation...");

            if ("markdown".equalsIgnoreCase(format) || "md".equalsIgnoreCase(format)) {
                MarkdownDocGenerator generator = new MarkdownDocGenerator(
                        !noToc,
                        !noMetrics,
                        true
                );
                generator.generate(result, outputPath);
            } else if ("html".equalsIgnoreCase(format)) {
                // HTML generator not yet implemented
                System.out.println("HTML output not yet implemented, generating Markdown instead...");
                MarkdownDocGenerator generator = new MarkdownDocGenerator(!noToc, !noMetrics, true);
                generator.generate(result, outputPath);
            } else {
                System.err.println("Unknown format: " + format + ". Supported: markdown, html");
                return 1;
            }

            System.out.println("\nDocumentation saved to: " + outputPath);
            return 0;

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            log.error("Documentation generation failed", e);
            return 1;
        }
    }
}
