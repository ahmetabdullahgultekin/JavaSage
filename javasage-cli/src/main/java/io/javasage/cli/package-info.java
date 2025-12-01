/**
 * Command-line interface for JavaSage.
 *
 * <p>This module provides the CLI entry point using Picocli:
 *
 * <h2>Commands</h2>
 * <ul>
 *   <li>{@code analyze} - Analyze Java source code</li>
 *   <li>{@code generate} - Generate documentation and diagrams</li>
 *   <li>{@code config} - Manage configuration</li>
 * </ul>
 *
 * <h2>Usage</h2>
 * <pre>
 * javasage analyze /path/to/project
 * javasage generate --format markdown --output docs/
 * javasage config --show
 * </pre>
 *
 * @since 1.0.0
 */
package io.javasage.cli;
