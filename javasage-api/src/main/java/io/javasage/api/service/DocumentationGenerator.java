package io.javasage.api.service;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.PackageInfo;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Service interface for generating documentation output.
 *
 * <p>Implementations of this interface generate documentation
 * in various formats (HTML, Markdown, etc.) from analyzed code.
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Implementations must be thread-safe</li>
 *   <li>Implementations must validate all parameters</li>
 *   <li>Implementations must create output directories if they don't exist</li>
 *   <li>Implementations should use templates for customizable output</li>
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
public interface DocumentationGenerator {

    /**
     * Generates complete documentation from the analysis result.
     *
     * <p>This generates documentation for all packages and classes
     * in the analysis result.
     *
     * @param result     the analysis result to document, must not be null
     * @param outputPath the directory to write documentation to, must not be null
     * @return list of paths to generated documentation files, never null
     * @throws IllegalArgumentException                      if result or outputPath is null
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    List<Path> generate(AnalysisResult result, Path outputPath);

    /**
     * Generates complete documentation with progress reporting.
     *
     * @param result     the analysis result to document, must not be null
     * @param outputPath the directory to write documentation to, must not be null
     * @param callback   the progress callback, must not be null
     * @return list of paths to generated documentation files, never null
     * @throws IllegalArgumentException                      if any parameter is null
     * @throws io.javasage.api.exception.GenerationException if generation fails or was cancelled
     * @see ProgressCallback
     */
    default List<Path> generate(AnalysisResult result, Path outputPath, ProgressCallback callback) {
        Objects.requireNonNull(callback, "callback must not be null");
        return generate(result, outputPath);
    }

    /**
     * Generates documentation for a single class.
     *
     * @param classInfo  the class to document, must not be null
     * @param outputPath the directory to write to, must not be null
     * @return path to the generated file, never null
     * @throws IllegalArgumentException                      if classInfo or outputPath is null
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    Path generateClassDoc(ClassInfo classInfo, Path outputPath);

    /**
     * Generates documentation for a package.
     *
     * @param packageInfo the package to document, must not be null
     * @param outputPath  the directory to write to, must not be null
     * @return path to the generated file, never null
     * @throws IllegalArgumentException                      if packageInfo or outputPath is null
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    Path generatePackageDoc(PackageInfo packageInfo, Path outputPath);

    /**
     * Generates documentation content as a string without writing to a file.
     *
     * <p>This method is useful for previewing documentation or when the caller
     * wants to handle file writing themselves.
     *
     * @param classInfo the class to document, must not be null
     * @return the documentation content, never null
     * @throws IllegalArgumentException                      if classInfo is null
     * @throws io.javasage.api.exception.GenerationException if generation fails
     */
    String generateClassDocContent(ClassInfo classInfo);

    /**
     * Returns the output format of this generator (e.g., "html", "markdown").
     *
     * @return the output format identifier, never null
     */
    String getFormat();

    /**
     * Returns the file extension used by this generator (e.g., ".html", ".md").
     *
     * @return the file extension including the dot, never null
     */
    String getFileExtension();

    /**
     * Returns the name of this generator for display purposes.
     *
     * @return the generator name, never null
     */
    default String getName() {
        return getClass().getSimpleName();
    }
}
