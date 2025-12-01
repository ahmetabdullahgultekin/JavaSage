package io.javasage.api.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Result of analyzing a Java project.
 *
 * <p>This is the main output of the analysis pipeline, containing
 * the parsed project structure and any computed metrics.
 *
 * @since 1.0.0
 */
public final class AnalysisResult {

    private final ProjectInfo project;
    private final CodeMetrics metrics;
    private final Instant analysisTime;
    private final long durationMillis;

    private AnalysisResult(Builder builder) {
        this.project = Objects.requireNonNull(builder.project, "project must not be null");
        this.metrics = builder.metrics;
        this.analysisTime = builder.analysisTime != null ? builder.analysisTime : Instant.now();
        this.durationMillis = builder.durationMillis;
    }

    /**
     * Creates a new builder for AnalysisResult.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    public ProjectInfo getProject() {
        return project;
    }

    public CodeMetrics getMetrics() {
        return metrics;
    }

    public Instant getAnalysisTime() {
        return analysisTime;
    }

    public long getDurationMillis() {
        return durationMillis;
    }

    @Override
    public String toString() {
        return String.format("AnalysisResult[%s, analyzed at %s, took %dms]",
                project.getName(), analysisTime, durationMillis);
    }

    /**
     * Builder for creating AnalysisResult instances.
     */
    public static final class Builder {
        private ProjectInfo project;
        private CodeMetrics metrics;
        private Instant analysisTime;
        private long durationMillis;

        private Builder() {
        }

        public Builder project(ProjectInfo project) {
            this.project = project;
            return this;
        }

        public Builder metrics(CodeMetrics metrics) {
            this.metrics = metrics;
            return this;
        }

        public Builder analysisTime(Instant analysisTime) {
            this.analysisTime = analysisTime;
            return this;
        }

        public Builder durationMillis(long durationMillis) {
            this.durationMillis = durationMillis;
            return this;
        }

        public AnalysisResult build() {
            return new AnalysisResult(this);
        }
    }
}
