package io.javasage.diagram.common;

import io.javasage.api.model.AnalysisResult;

/**
 * Base interface for diagram builders.
 *
 * <p>Provides a common contract for building different types of diagrams
 * from analysis results.
 *
 * @since 1.0.0
 */
public interface DiagramBuilder {

    /**
     * Builds the diagram content from analysis result.
     *
     * @param result the analysis result
     * @return the diagram content as string
     */
    String build(AnalysisResult result);

    /**
     * Gets the diagram type.
     *
     * @return the diagram type identifier
     */
    String getType();

    /**
     * Gets the file extension for this diagram type.
     *
     * @return the file extension (e.g., "puml", "mmd")
     */
    String getFileExtension();

    /**
     * Checks if the builder can render to image.
     *
     * @return true if image rendering is supported
     */
    default boolean supportsImageOutput() {
        return false;
    }

    /**
     * Renders the diagram to an image.
     *
     * @param diagramContent the diagram content
     * @param format         the output format (png, svg)
     * @return the image bytes
     * @throws UnsupportedOperationException if not supported
     */
    default byte[] renderToImage(String diagramContent, String format) {
        throw new UnsupportedOperationException("Image rendering not supported");
    }
}
