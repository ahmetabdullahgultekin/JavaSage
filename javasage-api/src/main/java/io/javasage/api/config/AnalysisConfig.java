package io.javasage.api.config;

import java.util.List;
import java.util.Objects;

/**
 * Configuration for code analysis.
 *
 * <p>This is an immutable configuration object containing settings
 * for how source code is analyzed. Use {@link #builder()} to create instances.
 *
 * @since 1.0.0
 */
public final class AnalysisConfig {

    private static final AnalysisConfig DEFAULTS = builder()
            .includePrivate(false)
            .includeTests(false)
            .maxDepth(10)
            .build();

    private final boolean includePrivate;
    private final boolean includeTests;
    private final int maxDepth;
    private final List<String> excludePatterns;
    private final List<String> includePatterns;

    private AnalysisConfig(Builder builder) {
        this.includePrivate = builder.includePrivate;
        this.includeTests = builder.includeTests;
        this.maxDepth = builder.maxDepth;
        this.excludePatterns = builder.excludePatterns != null ? List.copyOf(builder.excludePatterns) : List.of();
        this.includePatterns = builder.includePatterns != null ? List.copyOf(builder.includePatterns) : List.of();
    }

    /**
     * Returns the default analysis configuration.
     *
     * @return the default config
     */
    public static AnalysisConfig defaults() {
        return DEFAULTS;
    }

    /**
     * Creates a new builder for AnalysisConfig.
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
                .includePrivate(this.includePrivate)
                .includeTests(this.includeTests)
                .maxDepth(this.maxDepth)
                .excludePatterns(this.excludePatterns.isEmpty() ? null : this.excludePatterns)
                .includePatterns(this.includePatterns.isEmpty() ? null : this.includePatterns);
    }

    /**
     * Returns whether private members should be included in analysis.
     *
     * @return true to include private members
     */
    public boolean isIncludePrivate() {
        return includePrivate;
    }

    /**
     * Returns whether test code should be included in analysis.
     *
     * @return true to include test code
     */
    public boolean isIncludeTests() {
        return includeTests;
    }

    /**
     * Returns the maximum recursion depth for analysis.
     *
     * @return the max depth
     */
    public int getMaxDepth() {
        return maxDepth;
    }

    /**
     * Returns glob patterns for files to exclude.
     *
     * @return immutable list of exclude patterns, never null
     */
    public List<String> getExcludePatterns() {
        return excludePatterns;
    }

    /**
     * Returns glob patterns for files to include.
     *
     * @return immutable list of include patterns, never null
     */
    public List<String> getIncludePatterns() {
        return includePatterns;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AnalysisConfig that = (AnalysisConfig) o;
        return includePrivate == that.includePrivate &&
                includeTests == that.includeTests &&
                maxDepth == that.maxDepth &&
                Objects.equals(excludePatterns, that.excludePatterns) &&
                Objects.equals(includePatterns, that.includePatterns);
    }

    @Override
    public int hashCode() {
        return Objects.hash(includePrivate, includeTests, maxDepth, excludePatterns, includePatterns);
    }

    @Override
    public String toString() {
        return String.format("AnalysisConfig[includePrivate=%s, includeTests=%s, maxDepth=%d]",
                includePrivate, includeTests, maxDepth);
    }

    /**
     * Builder for creating AnalysisConfig instances.
     */
    public static final class Builder {
        private boolean includePrivate;
        private boolean includeTests;
        private int maxDepth = 10;
        private List<String> excludePatterns;
        private List<String> includePatterns;

        private Builder() {
        }

        /**
         * Sets whether to include private members.
         *
         * @param includePrivate true to include private members
         * @return this builder
         */
        public Builder includePrivate(boolean includePrivate) {
            this.includePrivate = includePrivate;
            return this;
        }

        /**
         * Sets whether to include test code.
         *
         * @param includeTests true to include test code
         * @return this builder
         */
        public Builder includeTests(boolean includeTests) {
            this.includeTests = includeTests;
            return this;
        }

        /**
         * Sets the maximum recursion depth.
         *
         * @param maxDepth the max depth, must be positive
         * @return this builder
         * @throws IllegalArgumentException if maxDepth is not positive
         */
        public Builder maxDepth(int maxDepth) {
            if (maxDepth <= 0) {
                throw new IllegalArgumentException("maxDepth must be positive");
            }
            this.maxDepth = maxDepth;
            return this;
        }

        /**
         * Sets the exclude patterns.
         *
         * @param excludePatterns the patterns, may be null
         * @return this builder
         */
        public Builder excludePatterns(List<String> excludePatterns) {
            this.excludePatterns = excludePatterns;
            return this;
        }

        /**
         * Sets the include patterns.
         *
         * @param includePatterns the patterns, may be null
         * @return this builder
         */
        public Builder includePatterns(List<String> includePatterns) {
            this.includePatterns = includePatterns;
            return this;
        }

        /**
         * Builds the AnalysisConfig instance.
         *
         * @return the built config
         */
        public AnalysisConfig build() {
            return new AnalysisConfig(this);
        }
    }
}
