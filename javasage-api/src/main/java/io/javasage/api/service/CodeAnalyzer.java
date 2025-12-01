package io.javasage.api.service;

import io.javasage.api.model.AnalysisResult;

import java.nio.file.Path;

/**
 * Service interface for analyzing Java source code.
 *
 * <p>Implementations of this interface parse Java source files and
 * extract structural information for documentation generation.
 *
 * @since 1.0.0
 */
public interface CodeAnalyzer {

    /**
     * Analyzes Java source code at the specified path.
     *
     * @param sourcePath the path to analyze (file or directory)
     * @return the analysis result containing project structure
     * @throws io.javasage.api.exception.ParseException    if parsing fails
     * @throws io.javasage.api.exception.AnalysisException if analysis fails
     */
    AnalysisResult analyze(Path sourcePath);

    /**
     * Checks if this analyzer supports the given path.
     *
     * @param path the path to check
     * @return true if this analyzer can analyze the path
     */
    boolean supports(Path path);
}
