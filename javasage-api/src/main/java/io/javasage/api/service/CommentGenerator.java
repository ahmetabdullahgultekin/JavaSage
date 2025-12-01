package io.javasage.api.service;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.PackageInfo;

import java.util.List;
import java.util.Objects;

/**
 * Service interface for generating AI-powered code comments.
 *
 * <p>Implementations of this interface use AI/LLM to generate
 * human-readable documentation for code elements.
 *
 * <h2>Implementation Requirements</h2>
 * <ul>
 *   <li>Implementations must be thread-safe</li>
 *   <li>Implementations must validate all parameters</li>
 *   <li>Implementations should handle rate limiting gracefully</li>
 * </ul>
 *
 * <h2>Error Handling Contract</h2>
 * <p>All generation methods follow consistent error handling:
 * <ul>
 *   <li>{@link IllegalArgumentException} for null parameters</li>
 *   <li>{@link io.javasage.api.exception.AIServiceException} for service failures</li>
 * </ul>
 *
 * <p>Generated comments are always non-null and non-empty when returned successfully.
 * All generation failures result in exceptions, never null returns.
 *
 * @since 1.0.0
 */
public interface CommentGenerator {

    /**
     * Generates a JavaDoc comment for a method.
     *
     * @param method the method to document, must not be null
     * @return generated JavaDoc comment, never null or empty
     * @throws IllegalArgumentException                     if method is null
     * @throws io.javasage.api.exception.AIServiceException if generation fails
     */
    String generateMethodComment(MethodInfo method);

    /**
     * Generates a JavaDoc comment for a method with class context.
     *
     * <p>Providing class context allows the AI to generate more relevant
     * documentation that considers the method's role within the class.
     *
     * @param method          the method to document, must not be null
     * @param containingClass the class containing this method, must not be null
     * @return generated JavaDoc comment, never null or empty
     * @throws IllegalArgumentException                     if method or containingClass is null
     * @throws io.javasage.api.exception.AIServiceException if generation fails
     */
    String generateMethodComment(MethodInfo method, ClassInfo containingClass);

    /**
     * Generates a summary description for a class.
     *
     * @param classInfo the class to summarize, must not be null
     * @return generated class summary, never null or empty
     * @throws IllegalArgumentException                     if classInfo is null
     * @throws io.javasage.api.exception.AIServiceException if generation fails
     */
    String generateClassSummary(ClassInfo classInfo);

    /**
     * Generates a summary description for a package.
     *
     * @param packageInfo the package to summarize, must not be null
     * @return generated package summary, never null or empty
     * @throws IllegalArgumentException                     if packageInfo is null
     * @throws io.javasage.api.exception.AIServiceException if generation fails
     */
    String generatePackageSummary(PackageInfo packageInfo);

    /**
     * Generates comments for multiple methods in batch.
     *
     * <p>Batch generation may be more efficient than individual calls
     * depending on the implementation.
     *
     * @param methods         the methods to document, must not be null or contain nulls
     * @param containingClass the class containing these methods, must not be null
     * @return list of generated comments in the same order as input methods, never null
     * @throws IllegalArgumentException                     if methods or containingClass is null,
     *                                                      or if methods contains null elements
     * @throws io.javasage.api.exception.AIServiceException if generation fails
     */
    default List<String> generateMethodComments(List<MethodInfo> methods, ClassInfo containingClass) {
        Objects.requireNonNull(methods, "methods must not be null");
        Objects.requireNonNull(containingClass, "containingClass must not be null");
        return methods.stream()
                .map(m -> generateMethodComment(m, containingClass))
                .toList();
    }

    /**
     * Checks if the AI service is available and ready.
     *
     * <p>This method should perform a lightweight health check,
     * not a full operation test.
     *
     * @return true if the service can generate comments
     */
    boolean isAvailable();

    /**
     * Returns the name of the underlying AI model being used.
     *
     * @return the model name, never null
     */
    default String getModelName() {
        return "unknown";
    }
}
