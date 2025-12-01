package io.javasage.api.config;

import io.javasage.api.model.DiagramType;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Set;

/**
 * Configuration for output generation.
 *
 * <p>This is an immutable configuration object containing settings
 * for where and how output is generated. Use {@link #builder()} to create instances.
 *
 * @since 1.0.0
 */
public final class OutputConfig {

    private static final OutputConfig DEFAULTS = builder()
            .outputDirectory(Paths.get("output"))
            .documentationFormat("markdown")
            .diagramFormat("puml")
            .enabledDiagramTypes(Set.of(DiagramType.CLASS, DiagramType.PACKAGE))
            .build();

    private final Path outputDirectory;
    private final String documentationFormat;
    private final String diagramFormat;
    private final Set<DiagramType> enabledDiagramTypes;
    private final boolean overwrite;

    private OutputConfig(Builder builder) {
        this.outputDirectory = Objects.requireNonNull(builder.outputDirectory, "outputDirectory must not be null");
        this.documentationFormat = Objects.requireNonNull(builder.documentationFormat, "documentationFormat must not be null");
        this.diagramFormat = Objects.requireNonNull(builder.diagramFormat, "diagramFormat must not be null");
        this.enabledDiagramTypes = builder.enabledDiagramTypes != null
                ? Set.copyOf(builder.enabledDiagramTypes)
                : Set.of();
        this.overwrite = builder.overwrite;
    }

    /**
     * Returns the default output configuration.
     *
     * @return the default config
     */
    public static OutputConfig defaults() {
        return DEFAULTS;
    }

    /**
     * Creates a new builder for OutputConfig.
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
                .outputDirectory(this.outputDirectory)
                .documentationFormat(this.documentationFormat)
                .diagramFormat(this.diagramFormat)
                .enabledDiagramTypes(this.enabledDiagramTypes.isEmpty() ? null : this.enabledDiagramTypes)
                .overwrite(this.overwrite);
    }

    /**
     * Returns the output directory path.
     *
     * @return the output directory, never null
     */
    public Path getOutputDirectory() {
        return outputDirectory;
    }

    /**
     * Returns the documentation format (e.g., "markdown", "html").
     *
     * @return the documentation format, never null
     */
    public String getDocumentationFormat() {
        return documentationFormat;
    }

    /**
     * Returns the diagram format (e.g., "puml", "mmd").
     *
     * @return the diagram format, never null
     */
    public String getDiagramFormat() {
        return diagramFormat;
    }

    /**
     * Returns the enabled diagram types.
     *
     * @return immutable set of enabled diagram types, never null
     */
    public Set<DiagramType> getEnabledDiagramTypes() {
        return enabledDiagramTypes;
    }

    /**
     * Returns whether existing files should be overwritten.
     *
     * @return true to overwrite existing files
     */
    public boolean isOverwrite() {
        return overwrite;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OutputConfig that = (OutputConfig) o;
        return overwrite == that.overwrite &&
                Objects.equals(outputDirectory, that.outputDirectory) &&
                Objects.equals(documentationFormat, that.documentationFormat) &&
                Objects.equals(diagramFormat, that.diagramFormat) &&
                Objects.equals(enabledDiagramTypes, that.enabledDiagramTypes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(outputDirectory, documentationFormat, diagramFormat, enabledDiagramTypes, overwrite);
    }

    @Override
    public String toString() {
        return String.format("OutputConfig[outputDirectory=%s, docFormat=%s, diagramFormat=%s]",
                outputDirectory, documentationFormat, diagramFormat);
    }

    /**
     * Builder for creating OutputConfig instances.
     */
    public static final class Builder {
        private Path outputDirectory = Paths.get("output");
        private String documentationFormat = "markdown";
        private String diagramFormat = "puml";
        private Set<DiagramType> enabledDiagramTypes;
        private boolean overwrite;

        private Builder() {
        }

        /**
         * Sets the output directory.
         *
         * @param outputDirectory the directory, must not be null
         * @return this builder
         * @throws IllegalArgumentException if outputDirectory is null
         */
        public Builder outputDirectory(Path outputDirectory) {
            if (outputDirectory == null) {
                throw new IllegalArgumentException("outputDirectory must not be null");
            }
            this.outputDirectory = outputDirectory;
            return this;
        }

        /**
         * Sets the documentation format.
         *
         * @param documentationFormat the format, must not be null or blank
         * @return this builder
         * @throws IllegalArgumentException if documentationFormat is null or blank
         */
        public Builder documentationFormat(String documentationFormat) {
            if (documentationFormat == null || documentationFormat.isBlank()) {
                throw new IllegalArgumentException("documentationFormat must not be null or blank");
            }
            this.documentationFormat = documentationFormat;
            return this;
        }

        /**
         * Sets the diagram format.
         *
         * @param diagramFormat the format, must not be null or blank
         * @return this builder
         * @throws IllegalArgumentException if diagramFormat is null or blank
         */
        public Builder diagramFormat(String diagramFormat) {
            if (diagramFormat == null || diagramFormat.isBlank()) {
                throw new IllegalArgumentException("diagramFormat must not be null or blank");
            }
            this.diagramFormat = diagramFormat;
            return this;
        }

        /**
         * Sets the enabled diagram types.
         *
         * @param enabledDiagramTypes the types, may be null for empty set
         * @return this builder
         */
        public Builder enabledDiagramTypes(Set<DiagramType> enabledDiagramTypes) {
            this.enabledDiagramTypes = enabledDiagramTypes;
            return this;
        }

        /**
         * Sets whether to overwrite existing files.
         *
         * @param overwrite true to overwrite
         * @return this builder
         */
        public Builder overwrite(boolean overwrite) {
            this.overwrite = overwrite;
            return this;
        }

        /**
         * Builds the OutputConfig instance.
         *
         * @return the built config
         */
        public OutputConfig build() {
            return new OutputConfig(this);
        }
    }
}
