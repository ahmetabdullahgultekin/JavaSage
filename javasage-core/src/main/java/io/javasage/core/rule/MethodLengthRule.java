package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule that checks method length.
 *
 * <p>Long methods are harder to understand, test, and maintain.
 * This rule flags methods that exceed configurable thresholds.
 *
 * @since 1.0.0
 */
public class MethodLengthRule implements Rule {

    private int warningThreshold = 30;
    private int errorThreshold = 50;

    @Override
    public String getId() {
        return "method-length";
    }

    @Override
    public String getName() {
        return "Method Length";
    }

    @Override
    public String getDescription() {
        return "Checks that methods do not exceed recommended length";
    }

    @Override
    public Severity getSeverity() {
        return Severity.WARNING;
    }

    @Override
    public String getCategory() {
        return "Maintainability";
    }

    /**
     * Sets the warning threshold for method lines.
     *
     * @param lines number of lines
     * @return this rule for chaining
     */
    public MethodLengthRule warningThreshold(int lines) {
        this.warningThreshold = lines;
        return this;
    }

    /**
     * Sets the error threshold for method lines.
     *
     * @param lines number of lines
     * @return this rule for chaining
     */
    public MethodLengthRule errorThreshold(int lines) {
        this.errorThreshold = lines;
        return this;
    }

    @Override
    public List<Violation> analyze(ClassInfo classInfo) {
        List<Violation> violations = new ArrayList<>();

        for (MethodInfo method : classInfo.getMethods()) {
            int lineCount = countLines(method);

            if (lineCount > errorThreshold) {
                violations.add(Violation.builder()
                        .ruleId(getId())
                        .message("Method '" + method.getName() + "' has " + lineCount +
                                " lines (max recommended: " + errorThreshold + ")")
                        .location(classInfo.getFullyQualifiedName() + "." + method.getName())
                        .severity(Severity.ERROR)
                        .suggestion("Consider breaking this method into smaller, focused methods")
                        .build());
            } else if (lineCount > warningThreshold) {
                violations.add(Violation.builder()
                        .ruleId(getId())
                        .message("Method '" + method.getName() + "' has " + lineCount +
                                " lines (recommended: < " + warningThreshold + ")")
                        .location(classInfo.getFullyQualifiedName() + "." + method.getName())
                        .severity(Severity.WARNING)
                        .suggestion("Consider refactoring to improve readability")
                        .build());
            }
        }

        return violations;
    }

    private int countLines(MethodInfo method) {
        String body = method.getBody();
        if (body == null || body.isEmpty()) {
            return 0;
        }
        return (int) body.lines().count();
    }
}
