/**
 * Immutable data model classes for JavaSage.
 *
 * <p>This package contains all value objects used throughout JavaSage:
 *
 * <h2>Code Structure Models</h2>
 * <ul>
 *   <li>{@link io.javasage.api.model.ClassInfo} - Class/interface/enum metadata</li>
 *   <li>{@link io.javasage.api.model.MethodInfo} - Method metadata with parameters</li>
 *   <li>{@link io.javasage.api.model.FieldInfo} - Field metadata</li>
 *   <li>{@link io.javasage.api.model.ParameterInfo} - Method parameter metadata</li>
 *   <li>{@link io.javasage.api.model.PackageInfo} - Package metadata</li>
 *   <li>{@link io.javasage.api.model.ProjectInfo} - Project-level aggregation</li>
 * </ul>
 *
 * <h2>Analysis Results</h2>
 * <ul>
 *   <li>{@link io.javasage.api.model.AnalysisResult} - Complete analysis output</li>
 *   <li>{@link io.javasage.api.model.CodeMetrics} - Code quality metrics</li>
 *   <li>{@link io.javasage.api.model.SourceLocation} - Source code location tracking</li>
 *   <li>{@link io.javasage.api.model.Relationship} - UML relationships</li>
 * </ul>
 *
 * <h2>Enumerations</h2>
 * <ul>
 *   <li>{@link io.javasage.api.model.ClassType} - Class/interface/enum/record types</li>
 *   <li>{@link io.javasage.api.model.Modifier} - Java modifiers</li>
 *   <li>{@link io.javasage.api.model.DiagramType} - UML diagram types</li>
 *   <li>{@link io.javasage.api.model.DocumentationFormat} - Output formats</li>
 * </ul>
 *
 * <h2>Design Principles</h2>
 * <p>All model classes in this package follow these patterns:
 * <ul>
 *   <li>Immutable - all fields are {@code final}, no setters</li>
 *   <li>Builder pattern - created via {@code .builder()} method</li>
 *   <li>Defensive copying - collections are copied on construction</li>
 *   <li>{@code toBuilder()} - create modified copies of instances</li>
 *   <li>Proper {@code equals()}/{@code hashCode()} contracts</li>
 * </ul>
 *
 * @since 1.0.0
 */
package io.javasage.api.model;
