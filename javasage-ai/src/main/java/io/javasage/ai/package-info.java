/**
 * AI/LLM integration module for JavaSage.
 *
 * <p>This module provides AI-powered documentation generation using Ollama:
 *
 * <h2>Key Classes</h2>
 * <ul>
 *   <li>{@code OllamaProvider} - LLMProvider implementation for Ollama</li>
 *   <li>{@code DefaultCommentGenerator} - AI-powered comment generation</li>
 * </ul>
 *
 * <h2>Features</h2>
 * <ul>
 *   <li>Local-only operation (no external API calls)</li>
 *   <li>Configurable model selection with profiles</li>
 *   <li>Retry logic for transient failures</li>
 *   <li>Health checks and graceful degradation</li>
 * </ul>
 *
 * @since 1.0.0
 */
package io.javasage.ai;
