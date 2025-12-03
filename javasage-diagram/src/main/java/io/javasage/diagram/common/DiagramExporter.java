package io.javasage.diagram.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Exports diagrams to various output formats.
 *
 * <p>Handles writing diagram content to files and converting
 * between different diagram formats.
 *
 * @since 1.0.0
 */
public class DiagramExporter {

    private static final Logger log = LoggerFactory.getLogger(DiagramExporter.class);

    private final Map<String, DiagramBuilder> builders;

    /**
     * Creates a new DiagramExporter.
     */
    public DiagramExporter() {
        this.builders = new ConcurrentHashMap<>();
    }

    /**
     * Registers a diagram builder.
     *
     * @param type    the diagram type
     * @param builder the builder
     */
    public void registerBuilder(String type, DiagramBuilder builder) {
        builders.put(type.toLowerCase(), builder);
        log.debug("Registered diagram builder: {}", type);
    }

    /**
     * Exports diagram content to a file.
     *
     * @param content   the diagram content
     * @param outputDir the output directory
     * @param fileName  the file name (without extension)
     * @param extension the file extension
     * @return the path to the created file
     * @throws IOException if writing fails
     */
    public Path export(String content, Path outputDir, String fileName, String extension) throws IOException {
        Files.createDirectories(outputDir);
        Path filePath = outputDir.resolve(fileName + "." + extension);
        Files.writeString(filePath, content, StandardCharsets.UTF_8);
        log.info("Exported diagram to: {}", filePath);
        return filePath;
    }

    /**
     * Exports diagram content with image rendering if supported.
     *
     * @param diagramType the diagram type
     * @param content     the diagram content
     * @param outputDir   the output directory
     * @param fileName    the file name
     * @param imageFormat the image format (png, svg, or null for text only)
     * @return the path to the created file
     * @throws IOException if writing fails
     */
    public Path exportWithImage(String diagramType, String content, Path outputDir,
                                String fileName, String imageFormat) throws IOException {
        DiagramBuilder builder = builders.get(diagramType.toLowerCase());
        if (builder == null) {
            throw new IllegalArgumentException("Unknown diagram type: " + diagramType);
        }

        // Export text version
        Path textPath = export(content, outputDir, fileName, builder.getFileExtension());

        // Export image if supported and requested
        if (imageFormat != null && builder.supportsImageOutput()) {
            try {
                byte[] imageBytes = builder.renderToImage(content, imageFormat);
                Path imagePath = outputDir.resolve(fileName + "." + imageFormat);
                Files.write(imagePath, imageBytes);
                log.info("Exported diagram image to: {}", imagePath);
            } catch (Exception e) {
                log.warn("Failed to render diagram to image: {}", e.getMessage());
            }
        }

        return textPath;
    }

    /**
     * Gets a builder by type.
     *
     * @param type the diagram type
     * @return the builder, or null if not found
     */
    public DiagramBuilder getBuilder(String type) {
        return builders.get(type.toLowerCase());
    }

    /**
     * Checks if a diagram type is supported.
     *
     * @param type the diagram type
     * @return true if supported
     */
    public boolean isSupported(String type) {
        return builders.containsKey(type.toLowerCase());
    }

    /**
     * Lists all supported diagram types.
     *
     * @return set of supported types
     */
    public java.util.Set<String> getSupportedTypes() {
        return java.util.Collections.unmodifiableSet(builders.keySet());
    }
}
