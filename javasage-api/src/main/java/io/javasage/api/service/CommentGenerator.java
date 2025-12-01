package io.javasage.api.service;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.PackageInfo;

/**
 * Service interface for generating AI-powered code comments.
 *
 * <p>Implementations of this interface use AI/LLM to generate
 * human-readable documentation for code elements.
 *
 * @since 1.0.0
 */
public interface CommentGenerator {

    /**
     * Generates a JavaDoc comment for a method.
     *
     * @param method the method to document
     * @return generated JavaDoc comment, or null if generation fails
     * @throws io.javasage.api.exception.AIServiceException if the AI service is unavailable
     */
    String generateMethodComment(MethodInfo method);

    /**
     * Generates a JavaDoc comment for a method with class context.
     *
     * @param method          the method to document
     * @param containingClass the class containing this method
     * @return generated JavaDoc comment
     * @throws io.javasage.api.exception.AIServiceException if the AI service is unavailable
     */
    String generateMethodComment(MethodInfo method, ClassInfo containingClass);

    /**
     * Generates a summary description for a class.
     *
     * @param classInfo the class to summarize
     * @return generated class summary
     * @throws io.javasage.api.exception.AIServiceException if the AI service is unavailable
     */
    String generateClassSummary(ClassInfo classInfo);

    /**
     * Generates a summary description for a package.
     *
     * @param packageInfo the package to summarize
     * @return generated package summary
     * @throws io.javasage.api.exception.AIServiceException if the AI service is unavailable
     */
    String generatePackageSummary(PackageInfo packageInfo);

    /**
     * Checks if the AI service is available and ready.
     *
     * @return true if the service can generate comments
     */
    boolean isAvailable();
}
