package io.javasage.core.analyzer;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.CodeMetrics;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.ProjectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Calculates code metrics for Java projects.
 *
 * <p>This calculator computes various metrics including lines of code,
 * complexity, coupling, cohesion, and documentation coverage.
 *
 * @since 1.0.0
 */
public class MetricsCalculator {

    private static final Logger log = LoggerFactory.getLogger(MetricsCalculator.class);

    private static final Pattern STATEMENT_PATTERN = Pattern.compile(
            "\\b(if|else|for|while|do|switch|case|catch|throw|return|break|continue)\\b");

    /**
     * Calculates metrics for an entire project.
     *
     * @param project the project to analyze
     * @return calculated metrics
     */
    public CodeMetrics calculate(ProjectInfo project) {
        log.info("Calculating metrics for project: {}", project.getName());

        List<ClassInfo> allClasses = project.getAllClasses();

        int totalClasses = 0;
        int totalInterfaces = 0;
        int totalEnums = 0;
        int totalRecords = 0;
        int totalMethods = 0;
        int totalFields = 0;
        int totalLinesOfCode = 0;
        int totalCommentLines = 0;

        for (ClassInfo cls : allClasses) {
            switch (cls.getClassType()) {
                case CLASS -> totalClasses++;
                case INTERFACE -> totalInterfaces++;
                case ENUM -> totalEnums++;
                case RECORD -> totalRecords++;
                case ANNOTATION -> totalInterfaces++;
            }

            totalMethods += cls.getMethods().size() + cls.getConstructors().size();
            totalFields += cls.getFields().size();

            if (cls.getSourceCode() != null) {
                int[] lineCounts = countLines(cls.getSourceCode());
                totalLinesOfCode += lineCounts[0];
                totalCommentLines += lineCounts[1];
            }
        }

        int totalTypes = totalClasses + totalInterfaces + totalEnums + totalRecords;
        double avgMethods = totalTypes > 0 ? (double) totalMethods / totalTypes : 0;
        double avgFields = totalTypes > 0 ? (double) totalFields / totalTypes : 0;
        double commentRatio = totalLinesOfCode > 0 ?
                (double) totalCommentLines / totalLinesOfCode : 0;

        return CodeMetrics.builder()
                .totalClasses(totalClasses)
                .totalInterfaces(totalInterfaces)
                .totalEnums(totalEnums)
                .totalRecords(totalRecords)
                .totalMethods(totalMethods)
                .totalFields(totalFields)
                .totalLinesOfCode(totalLinesOfCode)
                .totalCommentLines(totalCommentLines)
                .averageMethodsPerClass(avgMethods)
                .averageFieldsPerClass(avgFields)
                .commentRatio(commentRatio)
                .build();
    }

    /**
     * Calculates metrics for a single class.
     *
     * @param classInfo the class to analyze
     * @return class-level metrics
     */
    public ClassMetrics calculateClassMetrics(ClassInfo classInfo) {
        int methodCount = classInfo.getMethods().size() + classInfo.getConstructors().size();
        int fieldCount = classInfo.getFields().size();

        int[] lineCounts = classInfo.getSourceCode() != null ?
                countLines(classInfo.getSourceCode()) : new int[]{0, 0};
        int linesOfCode = lineCounts[0];
        int commentLines = lineCounts[1];

        double documentationCoverage = calculateDocumentationCoverage(classInfo);
        int totalComplexity = calculateTotalComplexity(classInfo);
        double avgComplexity = methodCount > 0 ? (double) totalComplexity / methodCount : 0;

        int publicMembers = countPublicMembers(classInfo);
        int privateMembers = countPrivateMembers(classInfo);

        return new ClassMetrics(
                classInfo.getQualifiedName(),
                methodCount,
                fieldCount,
                linesOfCode,
                commentLines,
                documentationCoverage,
                totalComplexity,
                avgComplexity,
                publicMembers,
                privateMembers
        );
    }

    /**
     * Calculates cyclomatic complexity for a method.
     *
     * @param method the method to analyze
     * @return cyclomatic complexity
     */
    public int calculateCyclomaticComplexity(MethodInfo method) {
        if (method.getBody() == null) {
            return 1; // Abstract or interface method
        }

        String body = method.getBody();
        int complexity = 1; // Base complexity

        Matcher matcher = STATEMENT_PATTERN.matcher(body);
        while (matcher.find()) {
            complexity++;
        }

        // Count logical operators
        complexity += countOccurrences(body, "&&");
        complexity += countOccurrences(body, "||");

        // Count ternary operators
        complexity += countOccurrences(body, "?");

        return complexity;
    }

    /**
     * Calculates documentation coverage for a class.
     *
     * @param classInfo the class to analyze
     * @return documentation coverage (0.0 to 1.0)
     */
    public double calculateDocumentationCoverage(ClassInfo classInfo) {
        int totalElements = 0;
        int documentedElements = 0;

        // Class documentation
        totalElements++;
        if (classInfo.getJavadoc() != null && !classInfo.getJavadoc().isEmpty()) {
            documentedElements++;
        }

        // Public method documentation
        for (MethodInfo method : classInfo.getMethods()) {
            if (method.isPublic()) {
                totalElements++;
                if (method.getJavadoc() != null && !method.getJavadoc().isEmpty()) {
                    documentedElements++;
                }
            }
        }

        // Public field documentation
        for (FieldInfo field : classInfo.getFields()) {
            if (field.isPublic()) {
                totalElements++;
                if (field.getJavadoc() != null && !field.getJavadoc().isEmpty()) {
                    documentedElements++;
                }
            }
        }

        return totalElements > 0 ? (double) documentedElements / totalElements : 1.0;
    }

    private int calculateTotalComplexity(ClassInfo classInfo) {
        int total = 0;
        for (MethodInfo method : classInfo.getMethods()) {
            total += calculateCyclomaticComplexity(method);
        }
        for (MethodInfo constructor : classInfo.getConstructors()) {
            total += calculateCyclomaticComplexity(constructor);
        }
        return total;
    }

    private int countPublicMembers(ClassInfo classInfo) {
        int count = 0;
        for (MethodInfo method : classInfo.getMethods()) {
            if (method.isPublic()) count++;
        }
        for (FieldInfo field : classInfo.getFields()) {
            if (field.isPublic()) count++;
        }
        return count;
    }

    private int countPrivateMembers(ClassInfo classInfo) {
        int count = 0;
        for (MethodInfo method : classInfo.getMethods()) {
            if (method.isPrivate()) count++;
        }
        for (FieldInfo field : classInfo.getFields()) {
            if (field.isPrivate()) count++;
        }
        return count;
    }

    private int[] countLines(String source) {
        if (source == null || source.isEmpty()) {
            return new int[]{0, 0};
        }

        int codeLines = 0;
        int commentLines = 0;
        boolean inBlockComment = false;

        for (String line : source.split("\n")) {
            String trimmed = line.trim();

            if (inBlockComment) {
                commentLines++;
                if (trimmed.contains("*/")) {
                    inBlockComment = false;
                }
            } else if (trimmed.startsWith("/*")) {
                commentLines++;
                if (!trimmed.contains("*/")) {
                    inBlockComment = true;
                }
            } else if (trimmed.startsWith("//")) {
                commentLines++;
            } else if (!trimmed.isEmpty()) {
                codeLines++;
            }
        }

        return new int[]{codeLines, commentLines};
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

    /**
     * Metrics for a single class.
     */
    public record ClassMetrics(
            String className,
            int methodCount,
            int fieldCount,
            int linesOfCode,
            int commentLines,
            double documentationCoverage,
            int totalComplexity,
            double averageComplexity,
            int publicMembers,
            int privateMembers
    ) {
        /**
         * Checks if the class might be a "God class" (too many responsibilities).
         *
         * @return true if class might be a God class
         */
        public boolean isPotentialGodClass() {
            return methodCount > 20 || fieldCount > 15 || linesOfCode > 500;
        }

        /**
         * Checks if the class has high complexity.
         *
         * @return true if complexity is high
         */
        public boolean hasHighComplexity() {
            return averageComplexity > 10;
        }

        /**
         * Checks if documentation coverage is low.
         *
         * @return true if documentation is lacking
         */
        public boolean hasLowDocumentation() {
            return documentationCoverage < 0.5;
        }
    }
}
