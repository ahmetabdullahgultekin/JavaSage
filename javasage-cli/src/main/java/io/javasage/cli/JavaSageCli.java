package io.javasage.cli;

import io.javasage.cli.command.AnalyzeCommand;
import io.javasage.cli.command.ConfigCommand;
import io.javasage.cli.command.DiagramCommand;
import io.javasage.cli.command.DocCommand;
import io.javasage.cli.command.MetricsCommand;
import io.javasage.cli.command.RulesCommand;
import io.javasage.cli.command.VersionCommand;
import io.javasage.cli.command.WatchCommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.concurrent.Callable;

/**
 * Main entry point for the JavaSage CLI.
 *
 * <p>JavaSage is an AI-powered Java code documentation and analysis tool
 * designed for 100% local/intranet operation.
 *
 * @since 1.0.0
 */
@Command(
        name = "javasage",
        version = "JavaSage 1.0.0-SNAPSHOT",
        description = "AI-powered Java code documentation and analysis tool",
        mixinStandardHelpOptions = true,
        subcommands = {
                AnalyzeCommand.class,
                DiagramCommand.class,
                DocCommand.class,
                ConfigCommand.class,
                MetricsCommand.class,
                RulesCommand.class,
                VersionCommand.class,
                WatchCommand.class
        }
)
public class JavaSageCli implements Callable<Integer> {

    @Option(names = {"-v", "--verbose"}, description = "Enable verbose output")
    private boolean verbose;

    @Option(names = {"-q", "--quiet"}, description = "Suppress non-essential output")
    private boolean quiet;

    @Option(names = {"-c", "--config"}, description = "Path to configuration file")
    private String configPath;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new JavaSageCli())
                .setExecutionExceptionHandler((ex, cmd, result) -> {
                    cmd.getErr().println("Error: " + ex.getMessage());
                    if (cmd.getParseResult().hasMatchedOption("--verbose")) {
                        ex.printStackTrace(cmd.getErr());
                    }
                    return 1;
                })
                .execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() {
        // If no subcommand is specified, print help
        CommandLine.usage(this, System.out);
        return 0;
    }

    public boolean isVerbose() {
        return verbose;
    }

    public boolean isQuiet() {
        return quiet;
    }

    public String getConfigPath() {
        return configPath;
    }
}
