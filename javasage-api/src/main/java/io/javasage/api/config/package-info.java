/**
 * Configuration classes for JavaSage.
 *
 * <p>This package contains immutable configuration DTOs that define
 * all settings for JavaSage operation. All configuration classes follow
 * the Builder pattern for construction.
 *
 * <h2>Configuration Hierarchy</h2>
 * <ul>
 *   <li>{@link io.javasage.api.config.JavaSageConfig} - Main configuration (root)</li>
 *   <li>{@link io.javasage.api.config.AnalysisConfig} - Analysis settings</li>
 *   <li>{@link io.javasage.api.config.AIConfig} - AI service settings</li>
 *   <li>{@link io.javasage.api.config.OutputConfig} - Output settings</li>
 * </ul>
 *
 * <h2>Example Usage</h2>
 * <pre>{@code
 * JavaSageConfig config = JavaSageConfig.builder()
 *     .projectPath(Paths.get("/path/to/project"))
 *     .analysis(AnalysisConfig.builder()
 *         .includePrivate(true)
 *         .build())
 *     .ai(AIConfig.builder()
 *         .model("codellama")
 *         .build())
 *     .verbose(true)
 *     .build();
 * }</pre>
 *
 * @since 1.0.0
 */
package io.javasage.api.config;
