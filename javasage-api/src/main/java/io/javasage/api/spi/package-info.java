/**
 * Service Provider Interface (SPI) for JavaSage plugins.
 *
 * <p>This package defines the extension points for JavaSage plugins.
 * Plugins can provide custom analyzers, generators, and other services.
 *
 * <h2>Creating a Plugin</h2>
 * <ol>
 *   <li>Implement the {@link io.javasage.api.spi.Plugin} interface</li>
 *   <li>Create a META-INF/services/io.javasage.api.spi.Plugin file</li>
 *   <li>List your implementation class in the file</li>
 * </ol>
 *
 * @since 1.0.0
 */
package io.javasage.api.spi;
