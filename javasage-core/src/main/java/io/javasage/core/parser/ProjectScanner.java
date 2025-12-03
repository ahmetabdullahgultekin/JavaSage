package io.javasage.core.parser;

import io.javasage.core.util.FileUtils;
import io.javasage.core.util.PathUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Scans project directories to find Java source files.
 *
 * <p>The scanner respects include/exclude patterns and can identify
 * common project structures (Maven, Gradle, etc.).
 *
 * @since 1.0.0
 */
public class ProjectScanner {

    private static final Logger log = LoggerFactory.getLogger(ProjectScanner.class);

    private static final List<String> DEFAULT_SOURCE_DIRS = List.of(
            "src/main/java",
            "src",
            "source",
            "java"
    );

    private static final List<String> DEFAULT_EXCLUDE_PATTERNS = List.of(
            "**/target/**",
            "**/build/**",
            "**/out/**",
            "**/bin/**",
            "**/.git/**",
            "**/.idea/**",
            "**/.gradle/**",
            "**/node_modules/**",
            "**/*Test.java",
            "**/*Tests.java",
            "**/test/**",
            "**/tests/**"
    );

    private final Set<String> includePatterns;
    private final Set<String> excludePatterns;

    /**
     * Creates a ProjectScanner with default patterns.
     */
    public ProjectScanner() {
        this(Set.of("**/*.java"), new HashSet<>(DEFAULT_EXCLUDE_PATTERNS));
    }

    /**
     * Creates a ProjectScanner with custom patterns.
     *
     * @param includePatterns patterns for files to include
     * @param excludePatterns patterns for files to exclude
     */
    public ProjectScanner(Set<String> includePatterns, Set<String> excludePatterns) {
        this.includePatterns = includePatterns != null ? Set.copyOf(includePatterns) : Set.of("**/*.java");
        this.excludePatterns = excludePatterns != null ? Set.copyOf(excludePatterns) : Set.of();
    }

    /**
     * Scans a directory for Java source files.
     *
     * @param directory the directory to scan
     * @return list of Java file paths
     * @throws IOException if scanning fails
     */
    public List<Path> scan(Path directory) throws IOException {
        Objects.requireNonNull(directory, "directory must not be null");

        if (!Files.isDirectory(directory)) {
            if (Files.isRegularFile(directory) && FileUtils.isJavaFile(directory)) {
                return List.of(directory);
            }
            throw new IOException("Path is not a directory or Java file: " + directory);
        }

        log.info("Scanning for Java files in: {}", directory);

        // Try to find source root
        Path sourceRoot = findSourceRoot(directory);
        log.debug("Using source root: {}", sourceRoot);

        try (Stream<Path> walk = Files.walk(sourceRoot)) {
            List<Path> files = walk
                    .filter(Files::isRegularFile)
                    .filter(this::matchesInclude)
                    .filter(this::notExcluded)
                    .sorted()
                    .collect(Collectors.toList());

            log.info("Found {} Java files", files.size());
            return files;
        }
    }

    /**
     * Scans a directory and groups files by package.
     *
     * @param directory the directory to scan
     * @return map of package name to file paths
     * @throws IOException if scanning fails
     */
    public Map<String, List<Path>> scanByPackage(Path directory) throws IOException {
        List<Path> files = scan(directory);
        Path sourceRoot = findSourceRoot(directory);

        Map<String, List<Path>> byPackage = new LinkedHashMap<>();

        for (Path file : files) {
            String packageName = PathUtils.getPackageFromPath(file, sourceRoot);
            byPackage.computeIfAbsent(packageName, k -> new ArrayList<>()).add(file);
        }

        return byPackage;
    }

    /**
     * Finds the source root directory within a project.
     *
     * @param directory the project directory
     * @return the source root directory
     */
    public Path findSourceRoot(Path directory) {
        // Check for common source directory structures
        for (String sourceDir : DEFAULT_SOURCE_DIRS) {
            Path candidate = directory.resolve(sourceDir);
            if (Files.isDirectory(candidate)) {
                log.debug("Found source directory: {}", candidate);
                return candidate;
            }
        }

        // Check if this is already a source directory
        try {
            if (containsJavaFiles(directory)) {
                return directory;
            }
        } catch (IOException e) {
            log.debug("Error checking for Java files: {}", e.getMessage());
        }

        return directory;
    }

    /**
     * Detects the project type based on directory structure.
     *
     * @param directory the project directory
     * @return the detected project type
     */
    public ProjectType detectProjectType(Path directory) {
        if (Files.exists(directory.resolve("pom.xml"))) {
            return ProjectType.MAVEN;
        }
        if (Files.exists(directory.resolve("build.gradle")) ||
                Files.exists(directory.resolve("build.gradle.kts"))) {
            return ProjectType.GRADLE;
        }
        if (Files.exists(directory.resolve(".project"))) {
            return ProjectType.ECLIPSE;
        }
        if (Files.exists(directory.resolve(".idea"))) {
            return ProjectType.INTELLIJ;
        }
        return ProjectType.UNKNOWN;
    }

    /**
     * Gets statistics about the scanned files.
     *
     * @param directory the directory to analyze
     * @return scan statistics
     * @throws IOException if scanning fails
     */
    public ScanStatistics getStatistics(Path directory) throws IOException {
        List<Path> files = scan(directory);

        long totalSize = 0;
        int totalLines = 0;

        for (Path file : files) {
            try {
                totalSize += Files.size(file);
                totalLines += Files.lines(file).count();
            } catch (IOException e) {
                log.debug("Error reading file {}: {}", file, e.getMessage());
            }
        }

        Map<String, Integer> byPackage = new HashMap<>();
        Path sourceRoot = findSourceRoot(directory);
        for (Path file : files) {
            String pkg = PathUtils.getPackageFromPath(file, sourceRoot);
            byPackage.merge(pkg.isEmpty() ? "(default)" : pkg, 1, Integer::sum);
        }

        return new ScanStatistics(
                files.size(),
                totalSize,
                totalLines,
                byPackage.size(),
                byPackage
        );
    }

    private boolean matchesInclude(Path path) {
        if (includePatterns.isEmpty()) {
            return path.toString().endsWith(".java");
        }

        return includePatterns.stream()
                .anyMatch(pattern -> PathUtils.matchesGlob(path, pattern));
    }

    private boolean notExcluded(Path path) {
        String pathString = path.toString().replace('\\', '/');

        return excludePatterns.stream()
                .noneMatch(pattern -> {
                    String regex = PathUtils.globToRegex(pattern);
                    return pathString.matches(".*" + regex.substring(1, regex.length() - 1) + ".*");
                });
    }

    private boolean containsJavaFiles(Path directory) throws IOException {
        try (Stream<Path> walk = Files.walk(directory, 2)) {
            return walk.anyMatch(p -> Files.isRegularFile(p) &&
                    p.getFileName().toString().endsWith(".java"));
        }
    }

    /**
     * Project types that can be detected.
     */
    public enum ProjectType {
        MAVEN, GRADLE, ECLIPSE, INTELLIJ, UNKNOWN
    }

    /**
     * Statistics about scanned files.
     */
    public record ScanStatistics(
            int fileCount,
            long totalBytes,
            int totalLines,
            int packageCount,
            Map<String, Integer> filesPerPackage
    ) {
        /**
         * Gets the average lines per file.
         */
        public double getAverageLinesPerFile() {
            return fileCount > 0 ? (double) totalLines / fileCount : 0;
        }

        /**
         * Gets the total size in a human-readable format.
         */
        public String getFormattedSize() {
            return FileUtils.formatFileSize(totalBytes);
        }
    }
}
