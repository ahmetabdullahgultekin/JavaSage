/**
 * Service interfaces for JavaSage operations.
 *
 * <p>This package defines the core service contracts:
 *
 * <h2>Analysis Services</h2>
 * <ul>
 *   <li>{@link io.javasage.api.service.CodeAnalyzer} - Source code analysis</li>
 * </ul>
 *
 * <h2>Generation Services</h2>
 * <ul>
 *   <li>{@link io.javasage.api.service.DiagramGenerator} - UML diagram generation</li>
 *   <li>{@link io.javasage.api.service.DocumentationGenerator} - Documentation output</li>
 *   <li>{@link io.javasage.api.service.CommentGenerator} - AI-powered comments</li>
 * </ul>
 *
 * <h2>AI Services</h2>
 * <ul>
 *   <li>{@link io.javasage.api.service.LLMProvider} - AI/LLM service abstraction</li>
 * </ul>
 *
 * <h2>Utility Interfaces</h2>
 * <ul>
 *   <li>{@link io.javasage.api.service.ProgressCallback} - Progress reporting</li>
 * </ul>
 *
 * <h2>Implementation Requirements</h2>
 * <p>All service implementations must:
 * <ul>
 *   <li>Be thread-safe</li>
 *   <li>Validate all parameters (fail-fast)</li>
 *   <li>Follow documented exception contracts</li>
 *   <li>Never return null (use Optional or empty collections)</li>
 * </ul>
 *
 * @since 1.0.0
 */
package io.javasage.api.service;
