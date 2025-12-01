package io.javasage.api.service;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.DiagramType;

import java.nio.file.Path;
import java.util.Set;

/**
 * Service interface for generating UML diagrams.
 *
 * <p>Implementations of this interface generate diagrams from
 * analyzed code structure.
 *
 * @since 1.0.0
 */
public interface DiagramGenerator {

    /**
     * Generates diagrams from the analysis result.
     *
     * @param result     the analysis result to generate diagrams from
     * @param outputPath the directory to write diagrams to
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    void generate(AnalysisResult result, Path outputPath);

    /**
     * Generates a specific type of diagram.
     *
     * @param result      the analysis result
     * @param diagramType the type of diagram to generate
     * @param outputPath  the directory to write to
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    void generate(AnalysisResult result, DiagramType diagramType, Path outputPath);

    /**
     * Returns the diagram types supported by this generator.
     *
     * @return set of supported diagram types
     */
    Set<DiagramType> supportedTypes();

    /**
     * Returns the output format of generated diagrams (e.g., "png", "svg").
     *
     * @return the output format
     */
    String getOutputFormat();
}
