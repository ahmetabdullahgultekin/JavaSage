package io.javasage.core.rule;

import java.util.Objects;

/**
 * Represents a rule violation found during analysis.
 *
 * @since 1.0.0
 */
public final class Violation {

    private final String ruleId;
    private final String message;
    private final String location;
    private final int line;
    private final Rule.Severity severity;
    private final String suggestion;

    private Violation(Builder builder) {
        this.ruleId = Objects.requireNonNull(builder.ruleId, "ruleId is required");
        this.message = Objects.requireNonNull(builder.message, "message is required");
        this.location = builder.location;
        this.line = builder.line;
        this.severity = Objects.requireNonNull(builder.severity, "severity is required");
        this.suggestion = builder.suggestion;
    }

    /**
     * Gets the ID of the rule that was violated.
     *
     * @return the rule ID
     */
    public String getRuleId() {
        return ruleId;
    }

    /**
     * Gets the violation message.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Gets the location (file path or class name) where the violation occurred.
     *
     * @return the location, or null if not specified
     */
    public String getLocation() {
        return location;
    }

    /**
     * Gets the line number where the violation occurred.
     *
     * @return the line number, or 0 if not specified
     */
    public int getLine() {
        return line;
    }

    /**
     * Gets the severity of this violation.
     *
     * @return the severity
     */
    public Rule.Severity getSeverity() {
        return severity;
    }

    /**
     * Gets a suggestion for how to fix this violation.
     *
     * @return the suggestion, or null if not specified
     */
    public String getSuggestion() {
        return suggestion;
    }

    /**
     * Creates a new builder for Violation.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(severity).append("] ");
        sb.append(ruleId).append(": ").append(message);
        if (location != null) {
            sb.append(" at ").append(location);
            if (line > 0) {
                sb.append(":").append(line);
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Violation violation = (Violation) o;
        return line == violation.line &&
               Objects.equals(ruleId, violation.ruleId) &&
               Objects.equals(message, violation.message) &&
               Objects.equals(location, violation.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ruleId, message, location, line);
    }

    /**
     * Builder for creating Violation instances.
     */
    public static final class Builder {
        private String ruleId;
        private String message;
        private String location;
        private int line;
        private Rule.Severity severity = Rule.Severity.WARNING;
        private String suggestion;

        private Builder() {}

        public Builder ruleId(String ruleId) {
            this.ruleId = ruleId;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder line(int line) {
            this.line = line;
            return this;
        }

        public Builder severity(Rule.Severity severity) {
            this.severity = severity;
            return this;
        }

        public Builder suggestion(String suggestion) {
            this.suggestion = suggestion;
            return this;
        }

        public Violation build() {
            return new Violation(this);
        }
    }
}
