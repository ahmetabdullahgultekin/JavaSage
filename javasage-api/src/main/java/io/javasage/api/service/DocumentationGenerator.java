package io.javasage.api.service;

import io.javasage.api.model.AnalysisResult;

import java.nio.file.Path;

/**
 * Service interface for generating documentation output.
 *
 * <p>Implementations of this interface generate documentation
 * in various formats (HTML, Markdown, etc.) from analyzed code.
 *
 * @since 1.0.0
 */
public interface DocumentationGenerator {

    /**
     * Generates documentation from the analysis result.
     *
     * @param result     the analysis result to document
     * @param outputPath the directory to write documentation to
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    void generate(AnalysisResult result, Path outputPath);

    /**
     * Returns the output format of this generator (e.g., "html", "markdown").
     *
     * @return the output format identifier
     */
    String getFormat();

    /**
     * Returns the file extension used by this generator (e.g., ".html", ".md").
     *
     * @return the file extension including the dot
     */
    String getFileExtension();
}
