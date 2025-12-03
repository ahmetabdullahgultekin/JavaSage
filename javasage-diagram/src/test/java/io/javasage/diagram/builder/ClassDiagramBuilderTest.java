package io.javasage.diagram.builder;

import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.api.model.ProjectInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ClassDiagramBuilder}.
 */
class ClassDiagramBuilderTest {

    private ClassDiagramBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new ClassDiagramBuilder();
    }

    @Test
    @DisplayName("Should return correct diagram type")
    void shouldReturnCorrectDiagramType() {
        assertThat(builder.getType()).isEqualTo("class");
    }

    @Test
    @DisplayName("Should return correct file extension")
    void shouldReturnCorrectFileExtension() {
        assertThat(builder.getFileExtension()).isEqualTo("puml");
    }

    @Test
    @DisplayName("Should generate PlantUML header and footer")
    void shouldGeneratePlantUmlHeaderAndFooter() {
        AnalysisResult result = createEmptyAnalysisResult();

        String diagram = builder.build(result);

        assertThat(diagram).startsWith("@startuml");
        assertThat(diagram).endsWith("@enduml\n");
    }

    @Test
    @DisplayName("Should include class definition")
    void shouldIncludeClassDefinition() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        AnalysisResult result = createAnalysisResult(classInfo);

        String diagram = builder.build(result);

        assertThat(diagram).contains("class TestClass");
    }

    @Test
    @DisplayName("Should include interface definition")
    void shouldIncludeInterfaceDefinition() {
        ClassInfo interfaceInfo = ClassInfo.builder()
                .name("TestInterface")
                .qualifiedName("io.test.TestInterface")
                .packageName("io.test")
                .classType(ClassType.INTERFACE)
                .build();

        AnalysisResult result = createAnalysisResult(interfaceInfo);

        String diagram = builder.build(result);

        assertThat(diagram).contains("interface TestInterface");
    }

    @Test
    @DisplayName("Should include abstract class definition")
    void shouldIncludeAbstractClassDefinition() {
        ClassInfo abstractClass = ClassInfo.builder()
                .name("AbstractClass")
                .qualifiedName("io.test.AbstractClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .modifiers(Set.of(Modifier.PUBLIC, Modifier.ABSTRACT))
                .build();

        AnalysisResult result = createAnalysisResult(abstractClass);

        String diagram = builder.build(result);

        assertThat(diagram).contains("abstract class AbstractClass");
    }

    @Test
    @DisplayName("Should include fields when configured")
    void shouldIncludeFieldsWhenConfigured() {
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

        AnalysisResult result = createAnalysisResult(classInfo);

        String diagram = builder.showFields(true).build(result);

        assertThat(diagram).contains("value");
        assertThat(diagram).contains("String");
    }

    @Test
    @DisplayName("Should hide fields when configured")
    void shouldHideFieldsWhenConfigured() {
        FieldInfo field = FieldInfo.builder()
                .name("hiddenField")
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

        AnalysisResult result = createAnalysisResult(classInfo);

        String diagram = builder.showFields(false).build(result);

        assertThat(diagram).doesNotContain("hiddenField");
    }

    @Test
    @DisplayName("Should include methods when configured")
    void shouldIncludeMethodsWhenConfigured() {
        MethodInfo method = MethodInfo.builder()
                .name("getValue")
                .returnType("String")
                .modifiers(Set.of(Modifier.PUBLIC))
                .parameters(List.of())
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.test.TestClass")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .methods(List.of(method))
                .build();

        AnalysisResult result = createAnalysisResult(classInfo);

        String diagram = builder.showMethods(true).build(result);

        assertThat(diagram).contains("getValue");
    }

    @Test
    @DisplayName("Should support fluent configuration")
    void shouldSupportFluentConfiguration() {
        ClassDiagramBuilder configured = builder
                .showFields(true)
                .showMethods(true)
                .showVisibility(true)
                .maxMethods(5);

        assertThat(configured).isSameAs(builder);
    }

    @Test
    @DisplayName("Should include inheritance relationship")
    void shouldIncludeInheritanceRelationship() {
        ClassInfo parent = ClassInfo.builder()
                .name("Parent")
                .qualifiedName("io.test.Parent")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();

        ClassInfo child = ClassInfo.builder()
                .name("Child")
                .qualifiedName("io.test.Child")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .superClass("Parent")
                .build();

        PackageInfo pkg = PackageInfo.builder()
                .name("io.test")
                .classes(List.of(parent, child))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test")
                .basePath(Path.of("/test"))
                .packages(List.of(pkg))
                .build();

        AnalysisResult result = AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();

        String diagram = builder.build(result);

        assertThat(diagram).contains("Parent <|-- Child");
    }

    private AnalysisResult createEmptyAnalysisResult() {
        ProjectInfo project = ProjectInfo.builder()
                .name("test")
                .basePath(Path.of("/test"))
                .packages(List.of())
                .build();

        return AnalysisResult.builder()
                .project(project)
                .analysisTime(Instant.now())
                .durationMillis(100)
                .build();
    }

    private AnalysisResult createAnalysisResult(ClassInfo classInfo) {
        PackageInfo pkg = PackageInfo.builder()
                .name(classInfo.getPackageName())
                .classes(List.of(classInfo))
                .build();

        ProjectInfo project = ProjectInfo.builder()
                .name("test")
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
