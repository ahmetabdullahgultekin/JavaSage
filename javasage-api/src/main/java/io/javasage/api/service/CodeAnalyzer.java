package io.javasage.api.service;

import io.javasage.api.model.AnalysisResult;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Service interface for analyzing Java source code.
 *
 * <p>Implementations of this interface parse Java source files and
 * extract structural information for documentation generation.
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Implementations must be thread-safe</li>
 *   <li>Implementations must validate all parameters</li>
 *   <li>Implementations should report progress for large codebases</li>
 * </ul>
 *
 * <h2>Error Handling Contract</h2>
 * <ul>
 *   <li>{@link IllegalArgumentException} for null or invalid parameters</li>
 *   <li>{@link io.javasage.api.exception.ParseException} for syntax errors in source</li>
 *   <li>{@link io.javasage.api.exception.AnalysisException} for other analysis failures</li>
 * </ul>
 *
 * @since 1.0.0
 */
public interface CodeAnalyzer {

    /**
     * Analyzes Java source code at the specified path.
     *
     * <p>If the path is a directory, all Java files within it are analyzed
     * recursively. If it is a file, only that file is analyzed.
     *
     * @param sourcePath the path to analyze (file or directory), must not be null
     * @return the analysis result containing project structure, never null
     * @throws IllegalArgumentException                    if sourcePath is null or does not exist
     * @throws io.javasage.api.exception.ParseException    if parsing fails due to syntax errors
     * @throws io.javasage.api.exception.AnalysisException if analysis fails for other reasons
     */
    AnalysisResult analyze(Path sourcePath);

    /**
     * Analyzes Java source code with progress reporting.
     *
     * <p>This overload allows callers to receive progress updates during
     * analysis of large codebases and to cancel the operation by returning
     * false from the callback.
     *
     * @param sourcePath the path to analyze (file or directory), must not be null
     * @param callback   the progress callback, must not be null
     * @return the analysis result containing project structure, never null
     * @throws IllegalArgumentException                    if sourcePath or callback is null
     * @throws io.javasage.api.exception.ParseException    if parsing fails due to syntax errors
     * @throws io.javasage.api.exception.AnalysisException if analysis fails or was cancelled
     * @see ProgressCallback
     */
    default AnalysisResult analyze(Path sourcePath, ProgressCallback callback) {
        Objects.requireNonNull(callback, "callback must not be null");
        return analyze(sourcePath);
    }

    /**
     * Checks if this analyzer supports the given path.
     *
     * <p>An analyzer supports a path if it can process the files at that location.
     * This method should be fast and not perform actual analysis.
     *
     * @param path the path to check, must not be null
     * @return true if this analyzer can analyze the path
     * @throws IllegalArgumentException if path is null
     */
    boolean supports(Path path);

    /**
     * Returns the name of this analyzer for display purposes.
     *
     * @return the analyzer name, never null or empty
     */
    default String getName() {
        return getClass().getSimpleName();
    }

    /**
     * Validates that the given path is not null.
     *
     * <p>Utility method for implementations to use in parameter validation.
     *
     * @param path        the path to validate
     * @param paramName   the parameter name for error messages
     * @throws IllegalArgumentException if path is null
     */
    static void requireNonNull(Path path, String paramName) {
        Objects.requireNonNull(path, paramName + " must not be null");
    }
}
