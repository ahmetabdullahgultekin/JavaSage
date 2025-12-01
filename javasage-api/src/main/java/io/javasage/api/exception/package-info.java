/**
 * Exception hierarchy for JavaSage.
 *
 * <p>All JavaSage exceptions extend {@link io.javasage.api.exception.JavaSageException},
 * allowing callers to catch all JavaSage errors with a single catch block.
 *
 * <h2>Exception Types</h2>
 * <ul>
 *   <li>{@link io.javasage.api.exception.JavaSageException} - Base exception (unchecked)</li>
 *   <li>{@link io.javasage.api.exception.ParseException} - Source code parsing errors</li>
 *   <li>{@link io.javasage.api.exception.AnalysisException} - Analysis failures</li>
 *   <li>{@link io.javasage.api.exception.GenerationException} - Output generation errors</li>
 *   <li>{@link io.javasage.api.exception.AIServiceException} - AI service errors</li>
 *   <li>{@link io.javasage.api.exception.ConfigurationException} - Configuration errors</li>
 * </ul>
 *
 * <h2>Exception Hierarchy</h2>
 * <pre>
 * RuntimeException
 *   └── JavaSageException
 *         ├── ParseException
 *         ├── AnalysisException
 *         ├── GenerationException
 *         ├── AIServiceException
 *         └── ConfigurationException
 * </pre>
 *
 * <h2>Design Decisions</h2>
 * <ul>
 *   <li>Unchecked exceptions - cleaner code, explicit handling optional</li>
 *   <li>Rich context - exceptions carry relevant debugging info</li>
 *   <li>Retriable flag - AIServiceException indicates if retry may help</li>
 * </ul>
 *
 * @since 1.0.0
 */
package io.javasage.api.exception;
