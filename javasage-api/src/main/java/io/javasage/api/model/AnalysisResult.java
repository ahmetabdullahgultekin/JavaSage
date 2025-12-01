package io.javasage.api.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Result of analyzing a Java project.
 *
 * <p>This is the main output of the analysis pipeline, containing
 * the parsed project structure and any computed metrics.
 * Use {@link #builder()} to create new instances or {@link #toBuilder()}
 * to create modified copies.
 *
 * <p>Equality is based on project, analysis time, and duration.
 *
 * @since 1.0.0
 */
public final class AnalysisResult {

    private final ProjectInfo project;
    private final CodeMetrics metrics;
    private final List<Relationship> relationships;
    private final Instant analysisTime;
    private final long durationMillis;

    private AnalysisResult(Builder builder) {
        this.project = Objects.requireNonNull(builder.project, "project must not be null");
        this.metrics = builder.metrics;
        this.relationships = builder.relationships != null ? List.copyOf(builder.relationships) : List.of();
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

    /**
     * Creates a builder pre-populated with this instance's values.
     * Useful for creating modified copies of immutable instances.
     *
     * @return a new builder with current values
     */
    public Builder toBuilder() {
        return new Builder()
                .project(this.project)
                .metrics(this.metrics)
                .relationships(this.relationships.isEmpty() ? null : this.relationships)
                .analysisTime(this.analysisTime)
                .durationMillis(this.durationMillis);
    }

    /**
     * Returns the analyzed project information.
     *
     * @return the project info, never null
     */
    public ProjectInfo getProject() {
        return project;
    }

    /**
     * Returns the computed code metrics.
     *
     * @return the metrics, or null if not computed
     */
    public CodeMetrics getMetrics() {
        return metrics;
    }

    /**
     * Returns the discovered relationships between classes.
     *
     * <p>Relationships include inheritance, implementation, dependencies,
     * and associations. These are used by {@link io.javasage.api.service.DiagramGenerator}
     * to draw UML diagrams.
     *
     * @return immutable list of relationships, never null
     */
    public List<Relationship> getRelationships() {
        return relationships;
    }

    /**
     * Returns when the analysis was performed.
     *
     * @return the analysis timestamp, never null
     */
    public Instant getAnalysisTime() {
        return analysisTime;
    }

    /**
     * Returns how long the analysis took.
     *
     * @return duration in milliseconds
     */
    public long getDurationMillis() {
        return durationMillis;
    }

    /**
     * Equality based on project, analysis time, and duration.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AnalysisResult that = (AnalysisResult) o;
        return durationMillis == that.durationMillis &&
                Objects.equals(project, that.project) &&
                Objects.equals(analysisTime, that.analysisTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(project, analysisTime, durationMillis);
    }

    @Override
    public String toString() {
        return String.format("AnalysisResult[%s, analyzed at %s, took %dms]",
                project.getName(), analysisTime, durationMillis);
    }

    /**
     * Builder for creating AnalysisResult instances.
     *
     * <p>Required field: {@code project}.
     */
    public static final class Builder {
        private ProjectInfo project;
        private CodeMetrics metrics;
        private List<Relationship> relationships;
        private Instant analysisTime;
        private long durationMillis;

        private Builder() {
        }

        /**
         * Sets the project information (required).
         *
         * @param project the project info
         * @return this builder
         * @throws IllegalArgumentException if project is null
         */
        public Builder project(ProjectInfo project) {
            if (project == null) {
                throw new IllegalArgumentException("project must not be null");
            }
            this.project = project;
            return this;
        }

        /**
         * Sets the code metrics.
         *
         * @param metrics the metrics
         * @return this builder
         */
        public Builder metrics(CodeMetrics metrics) {
            this.metrics = metrics;
            return this;
        }

        /**
         * Sets the discovered relationships.
         *
         * @param relationships the relationships, may be null for empty list
         * @return this builder
         */
        public Builder relationships(List<Relationship> relationships) {
            this.relationships = relationships;
            return this;
        }

        /**
         * Sets the analysis timestamp.
         *
         * @param analysisTime the timestamp, defaults to now if not set
         * @return this builder
         */
        public Builder analysisTime(Instant analysisTime) {
            this.analysisTime = analysisTime;
            return this;
        }

        /**
         * Sets the analysis duration.
         *
         * @param durationMillis duration in milliseconds
         * @return this builder
         * @throws IllegalArgumentException if durationMillis is negative
         */
        public Builder durationMillis(long durationMillis) {
            if (durationMillis < 0) {
                throw new IllegalArgumentException("durationMillis must not be negative");
            }
            this.durationMillis = durationMillis;
            return this;
        }

        /**
         * Builds the AnalysisResult instance.
         *
         * @return the built AnalysisResult
         * @throws NullPointerException if required fields are not set
         */
        public AnalysisResult build() {
            return new AnalysisResult(this);
        }
    }
}
