package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule that checks class complexity.
 *
 * <p>Complex classes are harder to understand and maintain. This rule
 * checks various complexity metrics:
 * <ul>
 *   <li>Number of methods</li>
 *   <li>Number of fields</li>
 *   <li>Total lines of code</li>
 * </ul>
 *
 * @since 1.0.0
 */
public class ClassComplexityRule implements Rule {

    private int maxMethods = 20;
    private int maxFields = 15;
    private int maxLines = 500;

    @Override
    public String getId() {
        return "class-complexity";
    }

    @Override
    public String getName() {
        return "Class Complexity";
    }

    @Override
    public String getDescription() {
        return "Checks that classes do not become too complex";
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
     * Sets the maximum number of methods allowed.
     *
     * @param max maximum methods
     * @return this rule for chaining
     */
    public ClassComplexityRule maxMethods(int max) {
        this.maxMethods = max;
        return this;
    }

    /**
     * Sets the maximum number of fields allowed.
     *
     * @param max maximum fields
     * @return this rule for chaining
     */
    public ClassComplexityRule maxFields(int max) {
        this.maxFields = max;
        return this;
    }

    /**
     * Sets the maximum number of lines allowed.
     *
     * @param max maximum lines
     * @return this rule for chaining
     */
    public ClassComplexityRule maxLines(int max) {
        this.maxLines = max;
        return this;
    }

    @Override
    public List<Violation> analyze(ClassInfo classInfo) {
        List<Violation> violations = new ArrayList<>();

        // Check method count
        int methodCount = classInfo.getMethods().size();
        if (methodCount > maxMethods) {
            violations.add(Violation.builder()
                    .ruleId(getId())
                    .message("Class has " + methodCount + " methods (max: " + maxMethods + ")")
                    .location(classInfo.getFullyQualifiedName())
                    .severity(getSeverity())
                    .suggestion("Consider splitting into smaller, focused classes")
                    .build());
        }

        // Check field count
        int fieldCount = classInfo.getFields().size();
        if (fieldCount > maxFields) {
            violations.add(Violation.builder()
                    .ruleId(getId())
                    .message("Class has " + fieldCount + " fields (max: " + maxFields + ")")
                    .location(classInfo.getFullyQualifiedName())
                    .severity(getSeverity())
                    .suggestion("Consider grouping related fields into separate classes")
                    .build());
        }

        // Check total lines
        int totalLines = estimateLines(classInfo);
        if (totalLines > maxLines) {
            violations.add(Violation.builder()
                    .ruleId(getId())
                    .message("Class has approximately " + totalLines + " lines (max: " + maxLines + ")")
                    .location(classInfo.getFullyQualifiedName())
                    .severity(Severity.ERROR)
                    .suggestion("This class is too large; refactor into smaller classes")
                    .build());
        }

        return violations;
    }

    private int estimateLines(ClassInfo classInfo) {
        int lines = 10; // Base for class declaration, imports, etc.

        // Add field declarations
        lines += classInfo.getFields().size() * 2;

        // Add method bodies
        for (MethodInfo method : classInfo.getMethods()) {
            String body = method.getBody();
            if (body != null && !body.isEmpty()) {
                lines += (int) body.lines().count();
            } else {
                lines += 5; // Estimate for method without body info
            }
        }

        return lines;
    }
}
