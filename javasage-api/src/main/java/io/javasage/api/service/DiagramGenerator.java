package io.javasage.api.service;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.DiagramType;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Service interface for generating UML diagrams.
 *
 * <p>Implementations of this interface generate diagrams from
 * analyzed code structure in various formats (PlantUML, Mermaid, etc.).
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Implementations must be thread-safe</li>
 *   <li>Implementations must validate all parameters</li>
 *   <li>Implementations must create output directories if they don't exist</li>
 * </ul>
 *
 * <h2>Error Handling Contract</h2>
 * <ul>
 *   <li>{@link IllegalArgumentException} for null or invalid parameters</li>
 *   <li>{@link io.javasage.api.exception.GenerationException} for generation failures</li>
 * </ul>
 *
 * @since 1.0.0
 */
public interface DiagramGenerator {

    /**
     * Generates all supported diagram types from the analysis result.
     *
     * <p>This is a convenience method that generates all diagram types
     * supported by this generator.
     *
     * @param result     the analysis result to generate diagrams from, must not be null
     * @param outputPath the directory to write diagrams to, must not be null
     * @return list of paths to generated diagram files, never null
     * @throws IllegalArgumentException                      if result or outputPath is null
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    List<Path> generateAll(AnalysisResult result, Path outputPath);

    /**
     * Generates all diagrams with progress reporting.
     *
     * @param result     the analysis result to generate diagrams from, must not be null
     * @param outputPath the directory to write diagrams to, must not be null
     * @param callback   the progress callback, must not be null
     * @return list of paths to generated diagram files, never null
     * @throws IllegalArgumentException                      if any parameter is null
     * @throws io.javasage.api.exception.GenerationException if generation fails or was cancelled
     * @see ProgressCallback
     */
    default List<Path> generateAll(AnalysisResult result, Path outputPath, ProgressCallback callback) {
        Objects.requireNonNull(callback, "callback must not be null");
        return generateAll(result, outputPath);
    }

    /**
     * Generates a specific type of diagram.
     *
     * @param result      the analysis result, must not be null
     * @param diagramType the type of diagram to generate, must not be null
     * @param outputPath  the directory to write to, must not be null
     * @return path to the generated diagram file, never null
     * @throws IllegalArgumentException                      if any parameter is null,
     *                                                       or if diagramType is not supported
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    Path generate(AnalysisResult result, DiagramType diagramType, Path outputPath);

    /**
     * Generates diagram source code without writing to a file.
     *
     * <p>This method is useful for previewing diagrams or when the caller
     * wants to handle file writing themselves.
     *
     * @param result      the analysis result, must not be null
     * @param diagramType the type of diagram to generate, must not be null
     * @return the diagram source code (PlantUML, Mermaid, etc.), never null
     * @throws IllegalArgumentException                      if any parameter is null,
     *                                                       or if diagramType is not supported
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    String generateSource(AnalysisResult result, DiagramType diagramType);

    /**
     * Returns the diagram types supported by this generator.
     *
     * @return immutable set of supported diagram types, never null or empty
     */
    Set<DiagramType> supportedTypes();

    /**
     * Checks if this generator supports the given diagram type.
     *
     * @param diagramType the diagram type to check, must not be null
     * @return true if this generator can produce the diagram type
     * @throws IllegalArgumentException if diagramType is null
     */
    default boolean supports(DiagramType diagramType) {
        if (diagramType == null) {
            throw new IllegalArgumentException("diagramType must not be null");
        }
        return supportedTypes().contains(diagramType);
    }

    /**
     * Returns the output format of generated diagrams (e.g., "puml", "mmd").
     *
     * @return the source format identifier, never null
     */
    String getSourceFormat();

    /**
     * Returns the file extension for generated diagram source files.
     *
     * @return the file extension including the dot (e.g., ".puml"), never null
     */
    default String getFileExtension() {
        return "." + getSourceFormat();
    }

    /**
     * Returns the name of this generator for display purposes.
     *
     * @return the generator name, never null
     */
    default String getName() {
        return getClass().getSimpleName();
    }
}
