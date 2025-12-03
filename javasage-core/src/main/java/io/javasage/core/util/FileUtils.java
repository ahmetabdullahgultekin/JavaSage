package io.javasage.core.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Utility methods for file operations.
 *
 * <p>This class provides common file operations used throughout JavaSage,
 * including reading, writing, and scanning files.
 *
 * @since 1.0.0
 */
public final class FileUtils {

    private static final Logger log = LoggerFactory.getLogger(FileUtils.class);

    private FileUtils() {
        // Utility class
    }

    /**
     * Reads a file as a string with UTF-8 encoding.
     *
     * @param path the file path
     * @return the file contents
     * @throws IOException if reading fails
     */
    public static String readString(Path path) throws IOException {
        return readString(path, StandardCharsets.UTF_8);
    }

    /**
     * Reads a file as a string with specified encoding.
     *
     * @param path    the file path
     * @param charset the character encoding
     * @return the file contents
     * @throws IOException if reading fails
     */
    public static String readString(Path path, Charset charset) throws IOException {
        return Files.readString(path, charset);
    }

    /**
     * Writes a string to a file with UTF-8 encoding.
     *
     * @param path    the file path
     * @param content the content to write
     * @throws IOException if writing fails
     */
    public static void writeString(Path path, String content) throws IOException {
        writeString(path, content, StandardCharsets.UTF_8);
    }

    /**
     * Writes a string to a file with specified encoding.
     *
     * @param path    the file path
     * @param content the content to write
     * @param charset the character encoding
     * @throws IOException if writing fails
     */
    public static void writeString(Path path, String content, Charset charset) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, charset);
    }

    /**
     * Finds all files matching a pattern in a directory.
     *
     * @param directory the directory to search
     * @param pattern   the glob pattern (e.g., "**/*.java")
     * @return list of matching file paths
     * @throws IOException if scanning fails
     */
    public static List<Path> findFiles(Path directory, String pattern) throws IOException {
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);

        try (Stream<Path> stream = Files.walk(directory)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> matcher.matches(directory.relativize(path)))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    /**
     * Finds all Java files in a directory.
     *
     * @param directory the directory to search
     * @return list of Java file paths
     * @throws IOException if scanning fails
     */
    public static List<Path> findJavaFiles(Path directory) throws IOException {
        return findFiles(directory, "**/*.java");
    }

    /**
     * Finds all files with specific extensions.
     *
     * @param directory  the directory to search
     * @param extensions the file extensions to match (without dot)
     * @return list of matching file paths
     * @throws IOException if scanning fails
     */
    public static List<Path> findByExtensions(Path directory, String... extensions) throws IOException {
        Set<String> extSet = Arrays.stream(extensions)
                .map(e -> e.startsWith(".") ? e : "." + e)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        try (Stream<Path> stream = Files.walk(directory)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName().toString().toLowerCase();
                        return extSet.stream().anyMatch(fileName::endsWith);
                    })
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    /**
     * Creates a directory and all parent directories.
     *
     * @param path the directory path
     * @throws IOException if creation fails
     */
    public static void createDirectories(Path path) throws IOException {
        Files.createDirectories(path);
    }

    /**
     * Deletes a file or directory recursively.
     *
     * @param path the path to delete
     * @throws IOException if deletion fails
     */
    public static void deleteRecursively(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }

        Files.walkFileTree(path, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    /**
     * Copies a directory recursively.
     *
     * @param source      the source directory
     * @param destination the destination directory
     * @throws IOException if copying fails
     */
    public static void copyDirectory(Path source, Path destination) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Path targetDir = destination.resolve(source.relativize(dir));
                Files.createDirectories(targetDir);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Path targetFile = destination.resolve(source.relativize(file));
                Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    /**
     * Gets the file extension.
     *
     * @param path the file path
     * @return the extension (without dot), or empty string if none
     */
    public static String getExtension(Path path) {
        String fileName = path.getFileName().toString();
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
    }

    /**
     * Gets the file name without extension.
     *
     * @param path the file path
     * @return the file name without extension
     */
    public static String getNameWithoutExtension(Path path) {
        String fileName = path.getFileName().toString();
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(0, lastDot) : fileName;
    }

    /**
     * Checks if a path exists and is a directory.
     *
     * @param path the path to check
     * @return true if path exists and is a directory
     */
    public static boolean isDirectory(Path path) {
        return Files.isDirectory(path);
    }

    /**
     * Checks if a path exists and is a regular file.
     *
     * @param path the path to check
     * @return true if path exists and is a regular file
     */
    public static boolean isFile(Path path) {
        return Files.isRegularFile(path);
    }

    /**
     * Checks if a path is a Java source file.
     *
     * @param path the path to check
     * @return true if path is a .java file
     */
    public static boolean isJavaFile(Path path) {
        return isFile(path) && path.getFileName().toString().endsWith(".java");
    }

    /**
     * Gets the size of a file.
     *
     * @param path the file path
     * @return the file size in bytes
     * @throws IOException if getting size fails
     */
    public static long getFileSize(Path path) throws IOException {
        return Files.size(path);
    }

    /**
     * Formats a file size in human-readable format.
     *
     * @param bytes the size in bytes
     * @return formatted size string (e.g., "1.5 MB")
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", bytes / (1024.0 * 1024));
        } else {
            return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
        }
    }
}
