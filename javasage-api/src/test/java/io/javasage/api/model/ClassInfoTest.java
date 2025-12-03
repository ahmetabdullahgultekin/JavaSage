package io.javasage.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ClassInfo}.
 */
class ClassInfoTest {

    @Test
    @DisplayName("Should build ClassInfo with all properties")
    void shouldBuildClassInfoWithAllProperties() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("TestClass")
                .qualifiedName("io.javasage.test.TestClass")
                .packageName("io.javasage.test")
                .classType(ClassType.CLASS)
                .visibility("public")
                .superClass("Object")
                .interfaces(List.of("Serializable"))
                .modifiers(Set.of(Modifier.PUBLIC))
                .build();

        assertThat(classInfo.getName()).isEqualTo("TestClass");
        assertThat(classInfo.getQualifiedName()).isEqualTo("io.javasage.test.TestClass");
        assertThat(classInfo.getPackageName()).isEqualTo("io.javasage.test");
        assertThat(classInfo.getClassType()).isEqualTo(ClassType.CLASS);
        assertThat(classInfo.getVisibility()).isEqualTo("public");
        assertThat(classInfo.getSuperClass()).isEqualTo("Object");
        assertThat(classInfo.getInterfaces()).containsExactly("Serializable");
    }

    @Test
    @DisplayName("Should identify interface correctly")
    void shouldIdentifyInterfaceCorrectly() {
        ClassInfo interfaceInfo = ClassInfo.builder()
                .name("TestInterface")
                .classType(ClassType.INTERFACE)
                .build();

        assertThat(interfaceInfo.isInterface()).isTrue();
        assertThat(interfaceInfo.isEnum()).isFalse();
        assertThat(interfaceInfo.isAbstract()).isFalse();
    }

    @Test
    @DisplayName("Should identify enum correctly")
    void shouldIdentifyEnumCorrectly() {
        ClassInfo enumInfo = ClassInfo.builder()
                .name("TestEnum")
                .classType(ClassType.ENUM)
                .build();

        assertThat(enumInfo.isEnum()).isTrue();
        assertThat(enumInfo.isInterface()).isFalse();
    }

    @Test
    @DisplayName("Should identify abstract class correctly")
    void shouldIdentifyAbstractClassCorrectly() {
        ClassInfo abstractClass = ClassInfo.builder()
                .name("AbstractClass")
                .classType(ClassType.CLASS)
                .modifiers(Set.of(Modifier.PUBLIC, Modifier.ABSTRACT))
                .build();

        assertThat(abstractClass.isAbstract()).isTrue();
        assertThat(abstractClass.isInterface()).isFalse();
    }

    @Test
    @DisplayName("Should handle empty fields and methods")
    void shouldHandleEmptyFieldsAndMethods() {
        ClassInfo classInfo = ClassInfo.builder()
                .name("EmptyClass")
                .build();

        assertThat(classInfo.getFields()).isEmpty();
        assertThat(classInfo.getMethods()).isEmpty();
        assertThat(classInfo.getConstructors()).isEmpty();
    }
}
