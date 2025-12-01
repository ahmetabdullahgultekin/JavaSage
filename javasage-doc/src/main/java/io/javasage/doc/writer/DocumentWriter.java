package io.javasage.doc.writer;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Interface for writing documentation output.
 *
 * <p>Abstracts the document writing mechanism to support different
 * output targets (files, streams, etc.).
 *
 * @since 1.0.0
 */
public interface DocumentWriter {

    /**
     * Writes content to the specified path.
     *
     * @param content the content to write
     * @param path    the output path
     * @throws IOException if writing fails
     */
    void write(String content, Path path) throws IOException;

    /**
     * Writes content to a named file in the output directory.
     *
     * @param content  the content to write
     * @param fileName the file name
     * @throws IOException if writing fails
     */
    void write(String content, String fileName) throws IOException;

    /**
     * Writes binary content to the specified path.
     *
     * @param content the binary content
     * @param path    the output path
     * @throws IOException if writing fails
     */
    void writeBytes(byte[] content, Path path) throws IOException;

    /**
     * Gets the base output directory.
     *
     * @return the output directory
     */
    Path getOutputDirectory();

    /**
     * Creates a subdirectory in the output directory.
     *
     * @param name the subdirectory name
     * @return the path to the created directory
     * @throws IOException if creation fails
     */
    Path createSubDirectory(String name) throws IOException;

    /**
     * Copies a resource to the output directory.
     *
     * @param resourcePath the resource path
     * @param targetName   the target file name
     * @throws IOException if copying fails
     */
    void copyResource(String resourcePath, String targetName) throws IOException;

    /**
     * Closes the writer and releases resources.
     *
     * @throws IOException if closing fails
     */
    void close() throws IOException;
}
