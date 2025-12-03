package io.javasage.doc.generator;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import io.javasage.api.model.CodeMetrics;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.api.model.ProjectInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link MarkdownDocGenerator}.
 */
class MarkdownDocGeneratorTest {

    private MarkdownDocGenerator generator;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        generator = new MarkdownDocGenerator();
    }

    @Test
    @DisplayName("Should return correct format")
    void shouldReturnCorrectFormat() {
        assertThat(generator.getFormat()).isEqualTo("markdown");
    }

    @Test
    @DisplayName("Should return correct file extension")
    void shouldReturnCorrectFileExtension() {
        assertThat(generator.getFileExtension()).isEqualTo(".md");
    }

    @Test
    @DisplayName("Should create output directory")
    void shouldCreateOutputDirectory() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createSimpleAnalysisResult();

        generator.generate(result, outputPath);

        assertThat(Files.exists(outputPath)).isTrue();
        assertThat(Files.isDirectory(outputPath)).isTrue();
    }

    @Test
    @DisplayName("Should create README.md")
    void shouldCreateReadme() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createSimpleAnalysisResult();

        generator.generate(result, outputPath);

        Path readmePath = outputPath.resolve("README.md");
        assertThat(Files.exists(readmePath)).isTrue();
    }

    @Test
    @DisplayName("Should include project name in README")
    void shouldIncludeProjectNameInReadme() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createSimpleAnalysisResult();

        generator.generate(result, outputPath);

        String readme = Files.readString(outputPath.resolve("README.md"));
        assertThat(readme).contains("test-project");
    }

    @Test
    @DisplayName("Should include table of contents when enabled")
    void shouldIncludeTableOfContentsWhenEnabled() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        MarkdownDocGenerator generatorWithToc = new MarkdownDocGenerator(true, true, true);
        AnalysisResult result = createSimpleAnalysisResult();

        generatorWithToc.generate(result, outputPath);

        String readme = Files.readString(outputPath.resolve("README.md"));
        assertThat(readme).contains("## Table of Contents");
    }

    @Test
    @DisplayName("Should include metrics when enabled")
    void shouldIncludeMetricsWhenEnabled() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createAnalysisResultWithMetrics();

        generator.generate(result, outputPath);

        String readme = Files.readString(outputPath.resolve("README.md"));
        assertThat(readme).contains("## Metrics");
        assertThat(readme).contains("Classes");
    }

    @Test
    @DisplayName("Should create package directory")
    void shouldCreatePackageDirectory() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createSimpleAnalysisResult();

        generator.generate(result, outputPath);

        Path packagePath = outputPath.resolve("io/test");
        assertThat(Files.exists(packagePath)).isTrue();
    }

    @Test
    @DisplayName("Should create package README")
    void shouldCreatePackageReadme() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createSimpleAnalysisResult();

        generator.generate(result, outputPath);

        Path packageReadme = outputPath.resolve("io/test/README.md");
        assertThat(Files.exists(packageReadme)).isTrue();
    }

    @Test
    @DisplayName("Should create class documentation")
    void shouldCreateClassDocumentation() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createSimpleAnalysisResult();

        generator.generate(result, outputPath);

        Path classDoc = outputPath.resolve("io/test/TestClass.md");
        assertThat(Files.exists(classDoc)).isTrue();
    }

    @Test
    @DisplayName("Should include class information in documentation")
    void shouldIncludeClassInformationInDocumentation() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createAnalysisResultWithClassDetails();

        generator.generate(result, outputPath);

        String classDoc = Files.readString(outputPath.resolve("io/test/TestClass.md"));
        assertThat(classDoc).contains("class TestClass");
        assertThat(classDoc).contains("io.test");
    }

    @Test
    @DisplayName("Should include methods in documentation")
    void shouldIncludeMethodsInDocumentation() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createAnalysisResultWithMethods();

        generator.generate(result, outputPath);

        String classDoc = Files.readString(outputPath.resolve("io/test/TestClass.md"));
        assertThat(classDoc).contains("## Methods");
        assertThat(classDoc).contains("getValue");
    }

    @Test
    @DisplayName("Should include fields in documentation")
    void shouldIncludeFieldsInDocumentation() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createAnalysisResultWithFields();

        generator.generate(result, outputPath);

        String classDoc = Files.readString(outputPath.resolve("io/test/TestClass.md"));
        assertThat(classDoc).contains("## Fields");
        assertThat(classDoc).contains("value");
        assertThat(classDoc).contains("String");
    }

    @Test
    @DisplayName("Should include navigation links")
    void shouldIncludeNavigationLinks() throws IOException {
        Path outputPath = tempDir.resolve("docs");
        AnalysisResult result = createSimpleAnalysisResult();

        generator.generate(result, outputPath);

        String classDoc = Files.readString(outputPath.resolve("io/test/TestClass.md"));
        assertThat(classDoc).contains("Back to Package");
        assertThat(classDoc).contains("Back to Index");
    }

    private AnalysisResult createSimpleAnalysisResult() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(classInfo))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test-project")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        return AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }

    private AnalysisResult createAnalysisResultWithMetrics() {
        AnalysisResult base = createSimpleAnalysisResult();

        CodeMetrics metrics = CodeMetrics.builder()
                .totalClasses(5)
                .totalInterfaces(2)
                .totalMethods(20)
                .totalFields(15)
                .averageMethodsPerClass(4.0)
                .averageFieldsPerClass(3.0)
                .build();

        return AnalysisResult.builder()
                .project(base.getProject())
                .metrics(metrics)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }

    private AnalysisResult createAnalysisResultWithClassDetails() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .modifiers(Set.of(Modifier.PUBLIC))
                .javadoc("A test class for documentation")
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(classInfo))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test-project")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        return AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }

    private AnalysisResult createAnalysisResultWithMethods() {
        MethodInfo method = MethodInfo.builder()
                .name("getValue")
                .returnType("String")
                .modifiers(Set.of(Modifier.PUBLIC))
                .parameters(List.of())
                .javadoc("Gets the value")
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .methods(List.of(method))
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(classInfo))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test-project")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        return AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }

    private AnalysisResult createAnalysisResultWithFields() {
        FieldInfo field = FieldInfo.builder()
                .name("value")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .fields(List.of(field))
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(classInfo))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test-project")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        return AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }
}
