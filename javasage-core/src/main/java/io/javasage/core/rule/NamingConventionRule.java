package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Rule that checks naming conventions.
 *
 * <p>Verifies that classes, methods, and fields follow Java naming conventions:
 * <ul>
 *   <li>Classes: PascalCase</li>
 *   <li>Methods: camelCase</li>
 *   <li>Fields: camelCase (or UPPER_SNAKE_CASE for constants)</li>
 * </ul>
 *
 * @since 1.0.0
 */
public class NamingConventionRule implements Rule {

    private static final Pattern PASCAL_CASE = Pattern.compile("^[A-Z][a-zA-Z0-9]*$");
    private static final Pattern CAMEL_CASE = Pattern.compile("^[a-z][a-zA-Z0-9]*$");
    private static final Pattern CONSTANT_CASE = Pattern.compile("^[A-Z][A-Z0-9_]*$");

    @Override
    public String getId() {
        return "naming-convention";
    }

    @Override
    public String getName() {
        return "Naming Convention";
    }

    @Override
    public String getDescription() {
        return "Checks that classes, methods, and fields follow Java naming conventions";
    }

    @Override
    public Severity getSeverity() {
        return Severity.WARNING;
    }

    @Override
    public String getCategory() {
        return "Style";
    }

    @Override
    public List<Violation> analyze(ClassInfo classInfo) {
        List<Violation> violations = new ArrayList<>();

        // Check class name
        String className = classInfo.getName();
        if (!PASCAL_CASE.matcher(className).matches()) {
            violations.add(Violation.builder()
                    .ruleId(getId())
                    .message("Class name '" + className + "' should be PascalCase")
                    .location(classInfo.getFullyQualifiedName())
                    .severity(getSeverity())
                    .suggestion("Rename to follow PascalCase convention")
                    .build());
        }

        // Check method names
        for (MethodInfo method : classInfo.getMethods()) {
            String methodName = method.getName();
            if (!CAMEL_CASE.matcher(methodName).matches() &&
                !methodName.startsWith("get") &&
                !methodName.startsWith("set") &&
                !methodName.startsWith("is")) {
                violations.add(Violation.builder()
                        .ruleId(getId())
                        .message("Method name '" + methodName + "' should be camelCase")
                        .location(classInfo.getFullyQualifiedName() + "." + methodName)
                        .severity(getSeverity())
                        .suggestion("Rename to follow camelCase convention")
                        .build());
            }
        }

        // Check field names
        for (FieldInfo field : classInfo.getFields()) {
            String fieldName = field.getName();
            boolean isConstant = field.getModifiers().contains("static") &&
                                field.getModifiers().contains("final");

            if (isConstant) {
                if (!CONSTANT_CASE.matcher(fieldName).matches()) {
                    violations.add(Violation.builder()
                            .ruleId(getId())
                            .message("Constant '" + fieldName + "' should be UPPER_SNAKE_CASE")
                            .location(classInfo.getFullyQualifiedName() + "." + fieldName)
                            .severity(getSeverity())
                            .suggestion("Rename to follow UPPER_SNAKE_CASE convention")
                            .build());
                }
            } else {
                if (!CAMEL_CASE.matcher(fieldName).matches()) {
                    violations.add(Violation.builder()
                            .ruleId(getId())
                            .message("Field name '" + fieldName + "' should be camelCase")
                            .location(classInfo.getFullyQualifiedName() + "." + fieldName)
                            .severity(getSeverity())
                            .suggestion("Rename to follow camelCase convention")
                            .build());
                }
            }
        }

        return violations;
    }
}
