package io.javasage.doc.writer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * File-based implementation of DocumentWriter.
 *
 * <p>Writes documentation to the file system.
 *
 * <p>Security: All paths are validated to prevent path traversal attacks.
 *
 * @since 1.0.0
 */
public class FileDocumentWriter implements DocumentWriter {

    private static final Logger log = LoggerFactory.getLogger(FileDocumentWriter.class);

    private final Path outputDirectory;

    /**
     * Creates a FileDocumentWriter with the specified output directory.
     *
     * @param outputDirectory the output directory
     * @throws IOException if the directory cannot be created
     */
    public FileDocumentWriter(Path outputDirectory) throws IOException {
        this.outputDirectory = outputDirectory.toAbsolutePath().normalize();
        Files.createDirectories(this.outputDirectory);
        log.info("Document writer initialized: {}", this.outputDirectory);
    }

    /**
     * Validates that the resolved path is contained within the output directory.
     * Prevents path traversal attacks (e.g., "../../../etc/passwd").
     *
     * @param resolvedPath the resolved absolute path
     * @throws SecurityException if path escapes the output directory
     */
    private void validatePathContainment(Path resolvedPath) {
        Path normalizedPath = resolvedPath.toAbsolutePath().normalize();
        if (!normalizedPath.startsWith(outputDirectory)) {
            throw new SecurityException("Path traversal attempt detected: " + resolvedPath +
                    " escapes output directory " + outputDirectory);
        }
    }

    @Override
    public void write(String content, Path path) throws IOException {
        Path fullPath = outputDirectory.resolve(path).normalize();
        validatePathContainment(fullPath);
        Files.createDirectories(fullPath.getParent());
        Files.writeString(fullPath, content, StandardCharsets.UTF_8);
        log.debug("Wrote file: {}", fullPath);
    }

    @Override
    public void write(String content, String fileName) throws IOException {
        write(content, Path.of(fileName));
    }

    @Override
    public void writeBytes(byte[] content, Path path) throws IOException {
        Path fullPath = outputDirectory.resolve(path).normalize();
        validatePathContainment(fullPath);
        Files.createDirectories(fullPath.getParent());
        Files.write(fullPath, content);
        log.debug("Wrote binary file: {}", fullPath);
    }

    @Override
    public Path getOutputDirectory() {
        return outputDirectory;
    }

    @Override
    public Path createSubDirectory(String name) throws IOException {
        Path subDir = outputDirectory.resolve(name).normalize();
        validatePathContainment(subDir);
        Files.createDirectories(subDir);
        return subDir;
    }

    @Override
    public void copyResource(String resourcePath, String targetName) throws IOException {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            Path target = outputDirectory.resolve(targetName).normalize();
            validatePathContainment(target);
            Files.createDirectories(target.getParent());
            Files.copy(is, target, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Copied resource to: {}", target);
        }
    }

    @Override
    public void close() {
        // Nothing to close for file-based writer
    }
}
