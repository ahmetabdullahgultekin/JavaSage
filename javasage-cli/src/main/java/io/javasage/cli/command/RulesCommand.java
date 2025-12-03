package io.javasage.cli.command;

import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ProjectInfo;
import io.javasage.cli.output.ConsoleOutput;
import io.javasage.cli.output.TableFormatter;
import io.javasage.core.parser.JavaSourceParser;
import io.javasage.core.rule.Rule;
import io.javasage.core.rule.RuleEngine;
import io.javasage.core.rule.Violation;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * CLI command for running code analysis rules.
 *
 * @since 1.0.0
 */
@Command(
        name = "rules",
        description = "Run code analysis rules and report violations",
        mixinStandardHelpOptions = true
)
public class RulesCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Source directory to analyze", defaultValue = "src")
    private Path sourcePath;

    @Option(names = {"-l", "--list"}, description = "List available rules")
    private boolean listRules;

    @Option(names = {"-e", "--enable"}, description = "Enable specific rules (comma-separated)")
    private String enableRules;

    @Option(names = {"-d", "--disable"}, description = "Disable specific rules (comma-separated)")
    private String disableRules;

    @Option(names = {"--severity"}, description = "Minimum severity to report (INFO, WARNING, ERROR, CRITICAL)")
    private Rule.Severity minSeverity = Rule.Severity.INFO;

    @Option(names = {"--no-color"}, description = "Disable colored output")
    private boolean noColor;

    @Option(names = {"-v", "--verbose"}, description = "Enable verbose output")
    private boolean verbose;

    private ConsoleOutput output;

    @Override
    public Integer call() {
        output = new ConsoleOutput();
        if (noColor) {
            output = output.withNoColor();
        }
        if (verbose) {
            output = output.withVerbose();
        }

        RuleEngine engine = new RuleEngine();
        configureRules(engine);

        if (listRules) {
            return listAvailableRules(engine);
        }

        return runAnalysis(engine);
    }

    private void configureRules(RuleEngine engine) {
        if (enableRules != null) {
            for (String ruleId : enableRules.split(",")) {
                engine.enable(ruleId.trim());
            }
        }

        if (disableRules != null) {
            for (String ruleId : disableRules.split(",")) {
                engine.disable(ruleId.trim());
            }
        }
    }

    private Integer listAvailableRules(RuleEngine engine) {
        output.header("Available Rules");

        TableFormatter table = new TableFormatter(output)
                .headers("ID", "Name", "Category", "Severity", "Enabled")
                .alignments(
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.CENTER,
                        TableFormatter.Alignment.CENTER
                );

        for (Rule rule : engine.getRules()) {
            table.row(
                    rule.getId(),
                    rule.getName(),
                    rule.getCategory(),
                    rule.getSeverity(),
                    engine.isEnabled(rule.getId()) ? "Yes" : "No"
            );
        }

        table.print();

        output.blank();
        output.info("Use --enable or --disable to configure rules");

        return 0;
    }

    private Integer runAnalysis(RuleEngine engine) {
        output.header("Code Analysis");
        output.info("Analyzing: " + sourcePath);
        output.blank();

        try {
            JavaSourceParser parser = new JavaSourceParser();
            ProjectInfo project = parser.parseDirectory(sourcePath);

            RuleEngine.AnalysisReport report = engine.analyze(project);

            printSummary(report);
            printViolations(report);

            int errorCount = countBySeverity(report, Rule.Severity.ERROR) +
                            countBySeverity(report, Rule.Severity.CRITICAL);

            return errorCount > 0 ? 1 : 0;

        } catch (Exception e) {
            output.error("Analysis failed: " + e.getMessage());
            if (verbose) {
                e.printStackTrace();
            }
            return 1;
        }
    }

    private void printSummary(RuleEngine.AnalysisReport report) {
        output.section("Summary");

        TableFormatter table = TableFormatter.metrics(output);
        table.row("Project", report.getProjectName());
        table.row("Classes Analyzed", report.getClassesAnalyzed());
        table.row("Total Violations", report.getViolationCount());
        table.print();

        output.blank();

        // Severity breakdown
        Map<Rule.Severity, Long> bySeverity = report.getViolationsBySeverity();
        if (!bySeverity.isEmpty()) {
            output.section("By Severity");
            TableFormatter severityTable = new TableFormatter(output)
                    .headers("Severity", "Count")
                    .alignments(TableFormatter.Alignment.LEFT, TableFormatter.Alignment.RIGHT);

            for (Rule.Severity sev : Rule.Severity.values()) {
                long count = bySeverity.getOrDefault(sev, 0L);
                if (count > 0) {
                    severityTable.row(sev.name(), count);
                }
            }
            severityTable.print();
        }

        // Rule breakdown
        Map<String, Long> byRule = report.getViolationsByRule();
        if (!byRule.isEmpty()) {
            output.section("By Rule");
            TableFormatter ruleTable = new TableFormatter(output)
                    .headers("Rule", "Violations")
                    .alignments(TableFormatter.Alignment.LEFT, TableFormatter.Alignment.RIGHT);

            byRule.entrySet().stream()
                    .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                    .forEach(e -> ruleTable.row(e.getKey(), e.getValue()));
            ruleTable.print();
        }
    }

    private void printViolations(RuleEngine.AnalysisReport report) {
        List<Violation> violations = report.getViolations().stream()
                .filter(v -> v.getSeverity().ordinal() >= minSeverity.ordinal())
                .toList();

        if (violations.isEmpty()) {
            output.blank();
            output.success("No violations found!");
            return;
        }

        output.section("Violations");

        for (Violation v : violations) {
            String prefix = switch (v.getSeverity()) {
                case CRITICAL -> output.color(ConsoleOutput.RED + ConsoleOutput.BOLD, "[CRITICAL]");
                case ERROR -> output.color(ConsoleOutput.RED, "[ERROR]");
                case WARNING -> output.color(ConsoleOutput.YELLOW, "[WARNING]");
                case INFO -> output.color(ConsoleOutput.BLUE, "[INFO]");
            };

            output.println(prefix + " " + v.getMessage());
            if (v.getLocation() != null) {
                output.println("    at " + v.getLocation() +
                        (v.getLine() > 0 ? ":" + v.getLine() : ""));
            }
            if (v.getSuggestion() != null && verbose) {
                output.println("    → " + v.getSuggestion());
            }
        }
    }

    private int countBySeverity(RuleEngine.AnalysisReport report, Rule.Severity severity) {
        return (int) report.getViolations().stream()
                .filter(v -> v.getSeverity() == severity)
                .count();
    }
}
