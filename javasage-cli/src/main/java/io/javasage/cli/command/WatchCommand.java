package io.javasage.cli.command;

import io.javasage.api.model.AnalysisResult;
import io.javasage.cli.output.ConsoleOutput;
import io.javasage.cli.watch.FileWatcher;
import io.javasage.core.cache.ParseCache;
import io.javasage.core.parser.JavaSourceParser;
import io.javasage.doc.generator.MarkdownDocGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.Callable;

/**
 * CLI command for watch mode - auto-regenerates docs on file changes.
 *
 * @since 1.0.0
 */
@Command(
        name = "watch",
        description = "Watch for file changes and auto-regenerate documentation",
        mixinStandardHelpOptions = true
)
public class WatchCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(WatchCommand.class);

    @Parameters(index = "0", description = "Source directory to watch", defaultValue = ".")
    private Path sourcePath;

    @Option(names = {"-o", "--output"}, description = "Output directory for documentation", defaultValue = "docs")
    private Path outputPath;

    @Option(names = {"-d", "--debounce"}, description = "Debounce delay in milliseconds", defaultValue = "500")
    private long debounceMs;

    @Option(names = {"--no-color"}, description = "Disable colored output")
    private boolean noColor;

    @Option(names = {"-v", "--verbose"}, description = "Enable verbose output")
    private boolean verbose;

    private ConsoleOutput output;
    private ParseCache parseCache;
    private JavaSourceParser parser;
    private MarkdownDocGenerator docGenerator;

    @Override
    public Integer call() {
        output = new ConsoleOutput();
        if (noColor) {
            output = output.withNoColor();
        }
        if (verbose) {
            output = output.withVerbose();
        }

        // Validate source path
        if (!Files.exists(sourcePath)) {
            output.error("Source path does not exist: " + sourcePath);
            return 1;
        }

        if (!Files.isDirectory(sourcePath)) {
            output.error("Source path must be a directory: " + sourcePath);
            return 1;
        }

        // Initialize components with caching for incremental builds
        parseCache = new ParseCache();
        parser = new JavaSourceParser(
                com.github.javaparser.ParserConfiguration.LanguageLevel.JAVA_21,
                java.util.Set.of("**/test/**", "**/target/**"),
                parseCache,
                true
        );
        docGenerator = new MarkdownDocGenerator();

        output.header("JavaSage Watch Mode");
        output.keyValue("Source", sourcePath.toAbsolutePath());
        output.keyValue("Output", outputPath.toAbsolutePath());
        output.keyValue("Debounce", debounceMs + "ms");
        output.blank();

        // Initial build
        output.section("Initial Build");
        if (!runBuild()) {
            output.warn("Initial build had errors, but continuing with watch mode");
        }

        // Start watching
        try (FileWatcher watcher = new FileWatcher(sourcePath, Duration.ofMillis(debounceMs), output)) {
            watcher.setChangeHandler(kind -> runBuild());
            watcher.start();

            // Keep running until interrupted
            while (watcher.isRunning()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            output.blank();
            output.info("Watch mode stopped");

        } catch (Exception e) {
            output.error("Failed to start file watcher: " + e.getMessage());
            log.error("Watch error", e);
            return 1;
        }

        return 0;
    }

    private boolean runBuild() {
        try {
            long startTime = System.currentTimeMillis();

            // Analyze
            output.debug("Analyzing source files...");
            AnalysisResult result = parser.analyze(sourcePath);

            // Generate docs
            output.debug("Generating documentation...");
            docGenerator.generate(result, outputPath);

            long duration = System.currentTimeMillis() - startTime;

            output.success(String.format("Generated docs for %d classes in %d packages (%.2fs)",
                    result.getProject().getTotalClassCount(),
                    result.getProject().getTotalPackageCount(),
                    duration / 1000.0));

            // Show cache stats in verbose mode
            if (verbose && parseCache != null) {
                output.debug("Cache: " + parseCache.getStatistics());
            }

            return true;

        } catch (Exception e) {
            output.error("Build failed: " + e.getMessage());
            log.error("Build error", e);
            return false;
        }
    }
}
