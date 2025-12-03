package io.javasage.core.rule;

import io.javasage.api.model.ClassInfo;

import java.util.List;

/**
 * Interface for custom code analysis rules.
 *
 * <p>Rules analyze code and report violations. They can be used to enforce
 * coding standards, detect anti-patterns, or check for best practices.
 *
 * @since 1.0.0
 */
public interface Rule {

    /**
     * Gets the unique identifier for this rule.
     *
     * @return the rule ID
     */
    String getId();

    /**
     * Gets the human-readable name of this rule.
     *
     * @return the rule name
     */
    String getName();

    /**
     * Gets the description of what this rule checks.
     *
     * @return the rule description
     */
    String getDescription();

    /**
     * Gets the severity level of violations from this rule.
     *
     * @return the severity
     */
    Severity getSeverity();

    /**
     * Gets the category this rule belongs to.
     *
     * @return the category
     */
    String getCategory();

    /**
     * Checks if this rule is enabled by default.
     *
     * @return true if enabled by default
     */
    default boolean isEnabledByDefault() {
        return true;
    }

    /**
     * Analyzes a class and returns any violations.
     *
     * @param classInfo the class to analyze
     * @return list of violations found
     */
    List<Violation> analyze(ClassInfo classInfo);

    /**
     * Severity levels for rule violations.
     */
    enum Severity {
        /** Informational - suggestions for improvement */
        INFO,
        /** Warning - potential issues that should be reviewed */
        WARNING,
        /** Error - definite problems that should be fixed */
        ERROR,
        /** Critical - severe issues that must be fixed immediately */
        CRITICAL
    }
}
