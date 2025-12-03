package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Rule that checks for Javadoc documentation.
 *
 * <p>Ensures that public classes and methods have proper documentation.
 *
 * @since 1.0.0
 */
public class JavadocRule implements Rule {

    private boolean requireClassJavadoc = true;
    private boolean requirePublicMethodJavadoc = true;
    private boolean requireParamTags = true;
    private boolean requireReturnTag = true;

    @Override
    public String getId() {
        return "javadoc";
    }

    @Override
    public String getName() {
        return "Javadoc Documentation";
    }

    @Override
    public String getDescription() {
        return "Checks that public APIs have proper Javadoc documentation";
    }

    @Override
    public Severity getSeverity() {
        return Severity.INFO;
    }

    @Override
    public String getCategory() {
        return "Documentation";
    }

    /**
     * Sets whether to require class-level Javadoc.
     *
     * @param require true to require
     * @return this rule for chaining
     */
    public JavadocRule requireClassJavadoc(boolean require) {
        this.requireClassJavadoc = require;
        return this;
    }

    /**
     * Sets whether to require Javadoc on public methods.
     *
     * @param require true to require
     * @return this rule for chaining
     */
    public JavadocRule requirePublicMethodJavadoc(boolean require) {
        this.requirePublicMethodJavadoc = require;
        return this;
    }

    @Override
    public List<Violation> analyze(ClassInfo classInfo) {
        List<Violation> violations = new ArrayList<>();
        Set<String> modifiers = classInfo.getModifiers();

        // Only check public classes
        if (!modifiers.contains("public")) {
            return violations;
        }

        // Check class Javadoc
        if (requireClassJavadoc) {
            String javadoc = classInfo.getJavadoc();
            if (javadoc == null || javadoc.isBlank()) {
                violations.add(Violation.builder()
                        .ruleId(getId())
                        .message("Public class '" + classInfo.getName() + "' is missing Javadoc")
                        .location(classInfo.getFullyQualifiedName())
                        .severity(getSeverity())
                        .suggestion("Add a Javadoc comment describing the class purpose")
                        .build());
            }
        }

        // Check public method Javadoc
        if (requirePublicMethodJavadoc) {
            for (MethodInfo method : classInfo.getMethods()) {
                if (method.getModifiers().contains("public") && !isGetterOrSetter(method)) {
                    String methodDoc = method.getJavadoc();
                    if (methodDoc == null || methodDoc.isBlank()) {
                        violations.add(Violation.builder()
                                .ruleId(getId())
                                .message("Public method '" + method.getName() + "' is missing Javadoc")
                                .location(classInfo.getFullyQualifiedName() + "." + method.getName())
                                .severity(getSeverity())
                                .suggestion("Add a Javadoc comment describing the method")
                                .build());
                    } else {
                        // Check for @param tags
                        if (requireParamTags && !method.getParameters().isEmpty()) {
                            for (var param : method.getParameters()) {
                                if (!methodDoc.contains("@param " + param.getName())) {
                                    violations.add(Violation.builder()
                                            .ruleId(getId())
                                            .message("Parameter '" + param.getName() + "' in method '" +
                                                    method.getName() + "' is not documented")
                                            .location(classInfo.getFullyQualifiedName() + "." + method.getName())
                                            .severity(Severity.INFO)
                                            .suggestion("Add @param " + param.getName() + " tag")
                                            .build());
                                }
                            }
                        }

                        // Check for @return tag
                        if (requireReturnTag && !isVoidMethod(method)) {
                            if (!methodDoc.contains("@return")) {
                                violations.add(Violation.builder()
                                        .ruleId(getId())
                                        .message("Method '" + method.getName() + "' is missing @return tag")
                                        .location(classInfo.getFullyQualifiedName() + "." + method.getName())
                                        .severity(Severity.INFO)
                                        .suggestion("Add @return tag describing the return value")
                                        .build());
                            }
                        }
                    }
                }
            }
        }

        return violations;
    }

    private boolean isGetterOrSetter(MethodInfo method) {
        String name = method.getName();
        return (name.startsWith("get") || name.startsWith("set") || name.startsWith("is")) &&
               name.length() > 3;
    }

    private boolean isVoidMethod(MethodInfo method) {
        String returnType = method.getReturnType();
        return returnType == null || returnType.equals("void");
    }
}
