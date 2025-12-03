package io.javasage.cli.command;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.CodeMetrics;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ProjectInfo;
import io.javasage.cli.output.ConsoleOutput;
import io.javasage.cli.output.TableFormatter;
import io.javasage.core.parser.JavaSourceParser;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * CLI command for displaying code metrics dashboard.
 *
 * @since 1.0.0
 */
@Command(
        name = "metrics",
        description = "Display code metrics dashboard for the project",
        mixinStandardHelpOptions = true
)
public class MetricsCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Source directory to analyze", defaultValue = "src")
    private Path sourcePath;

    @Option(names = {"-d", "--detailed"}, description = "Show detailed metrics per class")
    private boolean detailed;

    @Option(names = {"-t", "--top"}, description = "Show top N complex items", defaultValue = "10")
    private int topN;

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

        try {
            output.header("JavaSage Metrics Dashboard");

            JavaSourceParser parser = new JavaSourceParser();
            ProjectInfo project = parser.parseDirectory(sourcePath);

            printProjectSummary(project);
            printPackageMetrics(project);

            if (detailed) {
                printClassMetrics(project);
            }

            printTopComplexMethods(project);
            printTopLargestClasses(project);

            return 0;
        } catch (Exception e) {
            output.error("Analysis failed: " + e.getMessage());
            if (verbose) {
                e.printStackTrace();
            }
            return 1;
        }
    }

    private void printProjectSummary(ProjectInfo project) {
        output.section("Project Summary");

        int totalPackages = project.getPackages().size();
        int totalClasses = 0;
        int totalMethods = 0;
        int totalFields = 0;
        int totalLines = 0;

        for (PackageInfo pkg : project.getPackages()) {
            totalClasses += pkg.getClasses().size();
            for (ClassInfo cls : pkg.getClasses()) {
                totalMethods += cls.getMethods().size();
                totalFields += cls.getFields().size();
                CodeMetrics metrics = cls.getMetrics();
                if (metrics != null) {
                    totalLines += metrics.getLinesOfCode();
                }
            }
        }

        TableFormatter table = TableFormatter.metrics(output);
        table.row("Project", project.getName());
        table.row("Packages", totalPackages);
        table.row("Classes", totalClasses);
        table.row("Methods", totalMethods);
        table.row("Fields", totalFields);
        table.row("Total Lines", totalLines);
        table.print();
    }

    private void printPackageMetrics(ProjectInfo project) {
        output.section("Package Breakdown");

        TableFormatter table = new TableFormatter(output)
                .headers("Package", "Classes", "Methods", "Lines")
                .alignments(
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.RIGHT,
                        TableFormatter.Alignment.RIGHT,
                        TableFormatter.Alignment.RIGHT
                );

        for (PackageInfo pkg : project.getPackages()) {
            int methods = 0;
            int lines = 0;
            for (ClassInfo cls : pkg.getClasses()) {
                methods += cls.getMethods().size();
                CodeMetrics metrics = cls.getMetrics();
                if (metrics != null) {
                    lines += metrics.getLinesOfCode();
                }
            }
            table.row(
                    shortenPackage(pkg.getName()),
                    pkg.getClasses().size(),
                    methods,
                    lines
            );
        }

        table.print();
    }

    private void printClassMetrics(ProjectInfo project) {
        output.section("Class Details");

        TableFormatter table = new TableFormatter(output)
                .headers("Class", "Methods", "Fields", "Lines", "Complexity")
                .alignments(
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.RIGHT,
                        TableFormatter.Alignment.RIGHT,
                        TableFormatter.Alignment.RIGHT,
                        TableFormatter.Alignment.RIGHT
                );

        for (PackageInfo pkg : project.getPackages()) {
            for (ClassInfo cls : pkg.getClasses()) {
                CodeMetrics metrics = cls.getMetrics();
                int lines = metrics != null ? metrics.getLinesOfCode() : 0;
                int complexity = metrics != null ? metrics.getCyclomaticComplexity() : 0;

                table.row(
                        cls.getName(),
                        cls.getMethods().size(),
                        cls.getFields().size(),
                        lines,
                        complexity
                );
            }
        }

        table.print();
    }

    private void printTopComplexMethods(ProjectInfo project) {
        output.section("Top " + topN + " Complex Methods");

        List<MethodMetric> methodMetrics = new ArrayList<>();

        for (PackageInfo pkg : project.getPackages()) {
            for (ClassInfo cls : pkg.getClasses()) {
                for (MethodInfo method : cls.getMethods()) {
                    int complexity = estimateComplexity(method);
                    int lines = countLines(method);
                    methodMetrics.add(new MethodMetric(
                            cls.getName(),
                            method.getName(),
                            complexity,
                            lines
                    ));
                }
            }
        }

        methodMetrics.sort(Comparator.comparingInt(m -> -m.complexity));

        TableFormatter table = new TableFormatter(output)
                .headers("Class", "Method", "Complexity", "Lines")
                .alignments(
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.RIGHT,
                        TableFormatter.Alignment.RIGHT
                );

        methodMetrics.stream()
                .limit(topN)
                .forEach(m -> table.row(m.className, m.methodName, m.complexity, m.lines));

        table.print();
    }

    private void printTopLargestClasses(ProjectInfo project) {
        output.section("Top " + topN + " Largest Classes");

        List<ClassMetric> classMetrics = new ArrayList<>();

        for (PackageInfo pkg : project.getPackages()) {
            for (ClassInfo cls : pkg.getClasses()) {
                CodeMetrics metrics = cls.getMetrics();
                int lines = metrics != null ? metrics.getLinesOfCode() : estimateClassLines(cls);
                classMetrics.add(new ClassMetric(
                        pkg.getName(),
                        cls.getName(),
                        lines,
                        cls.getMethods().size()
                ));
            }
        }

        classMetrics.sort(Comparator.comparingInt(c -> -c.lines));

        TableFormatter table = new TableFormatter(output)
                .headers("Package", "Class", "Lines", "Methods")
                .alignments(
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.LEFT,
                        TableFormatter.Alignment.RIGHT,
                        TableFormatter.Alignment.RIGHT
                );

        classMetrics.stream()
                .limit(topN)
                .forEach(c -> table.row(shortenPackage(c.packageName), c.className, c.lines, c.methods));

        table.print();
    }

    private int estimateComplexity(MethodInfo method) {
        String body = method.getBody();
        if (body == null || body.isEmpty()) {
            return 1;
        }

        int complexity = 1;
        // Count decision points
        complexity += countOccurrences(body, "if ");
        complexity += countOccurrences(body, "if(");
        complexity += countOccurrences(body, "else if");
        complexity += countOccurrences(body, "for ");
        complexity += countOccurrences(body, "for(");
        complexity += countOccurrences(body, "while ");
        complexity += countOccurrences(body, "while(");
        complexity += countOccurrences(body, "case ");
        complexity += countOccurrences(body, "catch ");
        complexity += countOccurrences(body, "&&");
        complexity += countOccurrences(body, "||");
        complexity += countOccurrences(body, "?");

        return complexity;
    }

    private int countOccurrences(String text, String pattern) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(pattern, index)) != -1) {
            count++;
            index += pattern.length();
        }
        return count;
    }

    private int countLines(MethodInfo method) {
        String body = method.getBody();
        if (body == null || body.isEmpty()) {
            return 1;
        }
        return (int) body.lines().count();
    }

    private int estimateClassLines(ClassInfo cls) {
        int lines = 5; // Class declaration overhead
        lines += cls.getFields().size() * 2;
        for (MethodInfo method : cls.getMethods()) {
            lines += countLines(method) + 3; // Method signature overhead
        }
        return lines;
    }

    private String shortenPackage(String packageName) {
        if (packageName == null || packageName.length() <= 30) {
            return packageName != null ? packageName : "(default)";
        }
        String[] parts = packageName.split("\\.");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            sb.append(parts[i].charAt(0)).append(".");
        }
        sb.append(parts[parts.length - 1]);
        return sb.toString();
    }

    private record MethodMetric(String className, String methodName, int complexity, int lines) {}
    private record ClassMetric(String packageName, String className, int lines, int methods) {}
}
