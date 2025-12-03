package io.javasage.doc.viewmodel;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import io.javasage.api.model.ParameterInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ClassViewModel}.
 */
class ClassViewModelTest {

    @Test
    @DisplayName("Should expose class name")
    void shouldExposeClassName() {
        ClassInfo classInfo = createBasicClassInfo("TestClass", ClassType.CLASS);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getName()).isEqualTo("TestClass");
    }

    @Test
    @DisplayName("Should expose qualified name")
    void shouldExposeQualifiedName() {
        ClassInfo classInfo = createBasicClassInfo("TestClass", ClassType.CLASS);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getQualifiedName()).isEqualTo("io.test.TestClass");
    }

    @Test
    @DisplayName("Should expose package name")
    void shouldExposePackageName() {
        ClassInfo classInfo = createBasicClassInfo("TestClass", ClassType.CLASS);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getPackageName()).isEqualTo("io.test");
    }

    @Test
    @DisplayName("Should identify interface")
    void shouldIdentifyInterface() {
        ClassInfo classInfo = createBasicClassInfo("TestInterface", ClassType.INTERFACE);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.isInterface()).isTrue();
        assertThat(viewModel.getType()).isEqualTo("interface");
    }

    @Test
    @DisplayName("Should identify enum")
    void shouldIdentifyEnum() {
        ClassInfo classInfo = createBasicClassInfo("Status", ClassType.ENUM);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.isEnum()).isTrue();
        assertThat(viewModel.getType()).isEqualTo("enum");
    }

    @Test
    @DisplayName("Should identify abstract class")
    void shouldIdentifyAbstractClass() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("AbstractBase")
                .qualifiedName("io.test.AbstractBase")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .modifiers(Set.of(Modifier.PUBLIC, Modifier.ABSTRACT))
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.isAbstract()).isTrue();
        assertThat(viewModel.getType()).isEqualTo("abstract class");
    }

    @Test
    @DisplayName("Should expose javadoc")
    void shouldExposeJavadoc() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("Documented")
                .qualifiedName("io.test.Documented")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .javadoc("This is a documented class. It has multiple sentences.")
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getJavadoc()).isEqualTo("This is a documented class. It has multiple sentences.");
    }

    @Test
    @DisplayName("Should extract short description from javadoc")
    void shouldExtractShortDescriptionFromJavadoc() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("Documented")
                .qualifiedName("io.test.Documented")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .javadoc("First sentence here. More content follows.")
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getShortDescription()).isEqualTo("First sentence here.");
    }

    @Test
    @DisplayName("Should handle null javadoc gracefully")
    void shouldHandleNullJavadocGracefully() {
        ClassInfo classInfo = createBasicClassInfo("NoDoc", ClassType.CLASS);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getJavadoc()).isEmpty();
        assertThat(viewModel.getShortDescription()).isEmpty();
    }

    @Test
    @DisplayName("Should expose superclass")
    void shouldExposeSuperclass() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("Child")
                .qualifiedName("io.test.Child")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .superClass("Parent")
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getSuperClass()).isEqualTo("Parent");
    }

    @Test
    @DisplayName("Should filter out Object superclass")
    void shouldFilterOutObjectSuperclass() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("Simple")
                .qualifiedName("io.test.Simple")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .superClass("Object")
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getSuperClass()).isNull();
    }

    @Test
    @DisplayName("Should expose fields as FieldViewModels")
    void shouldExposeFieldsAsFieldViewModels() {
        FieldInfo field = FieldInfo.builder()
                .name("value")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("WithField")
                .qualifiedName("io.test.WithField")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .fields(List.of(field))
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getFields()).hasSize(1);
        assertThat(viewModel.getFields().get(0).getName()).isEqualTo("value");
    }

    @Test
    @DisplayName("Should expose public fields only")
    void shouldExposePublicFieldsOnly() {
        FieldInfo publicField = FieldInfo.builder()
                .name("publicField")
                .type("String")
                .modifiers(Set.of(Modifier.PUBLIC))
                .build();

        FieldInfo privateField = FieldInfo.builder()
                .name("privateField")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("Mixed")
                .qualifiedName("io.test.Mixed")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .fields(List.of(publicField, privateField))
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getPublicFields()).hasSize(1);
        assertThat(viewModel.getPublicFields().get(0).getName()).isEqualTo("publicField");
    }

    @Test
    @DisplayName("Should expose methods as MethodViewModels")
    void shouldExposeMethodsAsMethodViewModels() {
        MethodInfo method = MethodInfo.builder()
                .name("getValue")
                .returnType("String")
                .modifiers(Set.of(Modifier.PUBLIC))
                .parameters(List.of())
                .build();

        ClassInfo classInfo = ClassInfo.builder()
                .name("WithMethod")
                .qualifiedName("io.test.WithMethod")
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .methods(List.of(method))
                .build();
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getMethods()).hasSize(1);
        assertThat(viewModel.getMethods().get(0).getName()).isEqualTo("getValue");
    }

    @Test
    @DisplayName("Should generate doc file name")
    void shouldGenerateDocFileName() {
        ClassInfo classInfo = createBasicClassInfo("TestClass", ClassType.CLASS);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getDocFileName()).isEqualTo("TestClass.html");
    }

    @Test
    @DisplayName("Should generate anchor id")
    void shouldGenerateAnchorId() {
        ClassInfo classInfo = createBasicClassInfo("TestClass", ClassType.CLASS);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        assertThat(viewModel.getAnchorId()).isEqualTo("io_test_TestClass");
    }

    @Test
    @DisplayName("Should convert to map for templates")
    void shouldConvertToMapForTemplates() {
        ClassInfo classInfo = createBasicClassInfo("TestClass", ClassType.CLASS);
        ClassViewModel viewModel = new ClassViewModel(classInfo);

        Map<String, Object> map = viewModel.toMap();

        assertThat(map).containsKey("name");
        assertThat(map).containsKey("qualifiedName");
        assertThat(map).containsKey("packageName");
        assertThat(map).containsKey("type");
        assertThat(map.get("name")).isEqualTo("TestClass");
    }

    private ClassInfo createBasicClassInfo(String name, ClassType type) {
        return ClassInfo.builder()
                .name(name)
                .qualifiedName("io.test." + name)
                .packageName("io.test")
                .classType(type)
                .build();
    }
}
