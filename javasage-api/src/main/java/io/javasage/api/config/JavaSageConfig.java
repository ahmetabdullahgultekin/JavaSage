package io.javasage.api.config;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Main configuration for JavaSage.
 *
 * <p>This is an immutable configuration object containing all settings
 * for JavaSage operation. Use {@link #builder()} to create instances.
 *
 * @since 1.0.0
 */
public final class JavaSageConfig {

    private final Path projectPath;
    private final AnalysisConfig analysis;
    private final AIConfig ai;
    private final OutputConfig output;
    private final boolean verbose;

    private JavaSageConfig(Builder builder) {
        this.projectPath = Objects.requireNonNull(builder.projectPath, "projectPath must not be null");
        this.analysis = builder.analysis != null ? builder.analysis : AnalysisConfig.defaults();
        this.ai = builder.ai != null ? builder.ai : AIConfig.defaults();
        this.output = builder.output != null ? builder.output : OutputConfig.defaults();
        this.verbose = builder.verbose;
    }

    /**
     * Creates a new builder for JavaSageConfig.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a builder pre-populated with this instance's values.
     *
     * @return a new builder with current values
     */
    public Builder toBuilder() {
        return new Builder()
                .projectPath(this.projectPath)
                .analysis(this.analysis)
                .ai(this.ai)
                .output(this.output)
                .verbose(this.verbose);
    }

    /**
     * Returns the path to the project being analyzed.
     *
     * @return the project path, never null
     */
    public Path getProjectPath() {
        return projectPath;
    }

    /**
     * Returns the analysis configuration.
     *
     * @return the analysis config, never null
     */
    public AnalysisConfig getAnalysis() {
        return analysis;
    }

    /**
     * Returns the AI service configuration.
     *
     * @return the AI config, never null
     */
    public AIConfig getAi() {
        return ai;
    }

    /**
     * Returns the output configuration.
     *
     * @return the output config, never null
     */
    public OutputConfig getOutput() {
        return output;
    }

    /**
     * Returns whether verbose output is enabled.
     *
     * @return true if verbose mode is enabled
     */
    public boolean isVerbose() {
        return verbose;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JavaSageConfig that = (JavaSageConfig) o;
        return verbose == that.verbose &&
                Objects.equals(projectPath, that.projectPath) &&
                Objects.equals(analysis, that.analysis) &&
                Objects.equals(ai, that.ai) &&
                Objects.equals(output, that.output);
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectPath, analysis, ai, output, verbose);
    }

    @Override
    public String toString() {
        return String.format("JavaSageConfig[projectPath=%s, verbose=%s]", projectPath, verbose);
    }

    /**
     * Builder for creating JavaSageConfig instances.
     */
    public static final class Builder {
        private Path projectPath;
        private AnalysisConfig analysis;
        private AIConfig ai;
        private OutputConfig output;
        private boolean verbose;

        private Builder() {
        }

        /**
         * Sets the project path (required).
         *
         * @param projectPath the project path
         * @return this builder
         * @throws IllegalArgumentException if projectPath is null
         */
        public Builder projectPath(Path projectPath) {
            if (projectPath == null) {
                throw new IllegalArgumentException("projectPath must not be null");
            }
            this.projectPath = projectPath;
            return this;
        }

        /**
         * Sets the analysis configuration.
         *
         * @param analysis the analysis config
         * @return this builder
         */
        public Builder analysis(AnalysisConfig analysis) {
            this.analysis = analysis;
            return this;
        }

        /**
         * Sets the AI configuration.
         *
         * @param ai the AI config
         * @return this builder
         */
        public Builder ai(AIConfig ai) {
            this.ai = ai;
            return this;
        }

        /**
         * Sets the output configuration.
         *
         * @param output the output config
         * @return this builder
         */
        public Builder output(OutputConfig output) {
            this.output = output;
            return this;
        }

        /**
         * Sets verbose mode.
         *
         * @param verbose true to enable verbose output
         * @return this builder
         */
        public Builder verbose(boolean verbose) {
            this.verbose = verbose;
            return this;
        }

        /**
         * Builds the JavaSageConfig instance.
         *
         * @return the built config
         * @throws NullPointerException if required fields are not set
         */
        public JavaSageConfig build() {
            return new JavaSageConfig(this);
        }
    }
}
