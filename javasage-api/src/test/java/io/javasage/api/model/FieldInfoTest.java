package io.javasage.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link FieldInfo}.
 */
class FieldInfoTest {

    @Test
    @DisplayName("Should build FieldInfo with all properties")
    void shouldBuildFieldInfoWithAllProperties() {
        FieldInfo field = FieldInfo.builder()
                .name("testField")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE, Modifier.FINAL))
                .annotations(List.of("@NotNull"))
                .initializer("\"default\"")
                .javadoc("A test field")
                .build();

        assertThat(field.getName()).isEqualTo("testField");
        assertThat(field.getType()).isEqualTo("String");
        assertThat(field.getModifiers()).containsExactlyInAnyOrder(Modifier.PRIVATE, Modifier.FINAL);
        assertThat(field.getAnnotations()).containsExactly("@NotNull");
        assertThat(field.getInitializer()).isEqualTo("\"default\"");
        assertThat(field.getJavadoc()).isEqualTo("A test field");
    }

    @Test
    @DisplayName("Should identify public field correctly")
    void shouldIdentifyPublicFieldCorrectly() {
        FieldInfo publicField = FieldInfo.builder()
                .name("publicField")
                .type("int")
                .modifiers(Set.of(Modifier.PUBLIC))
                .build();

        assertThat(publicField.isPublic()).isTrue();
        assertThat(publicField.isPrivate()).isFalse();
        assertThat(publicField.isProtected()).isFalse();
    }

    @Test
    @DisplayName("Should identify private field correctly")
    void shouldIdentifyPrivateFieldCorrectly() {
        FieldInfo privateField = FieldInfo.builder()
                .name("privateField")
                .type("int")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        assertThat(privateField.isPrivate()).isTrue();
        assertThat(privateField.isPublic()).isFalse();
    }

    @Test
    @DisplayName("Should identify static final field correctly")
    void shouldIdentifyStaticFinalFieldCorrectly() {
        FieldInfo constant = FieldInfo.builder()
                .name("CONSTANT")
                .type("String")
                .modifiers(Set.of(Modifier.PUBLIC, Modifier.STATIC, Modifier.FINAL))
                .build();

        assertThat(constant.isStatic()).isTrue();
        assertThat(constant.isFinal()).isTrue();
        assertThat(constant.isPublic()).isTrue();
    }

    @Test
    @DisplayName("Should handle empty modifiers and annotations")
    void shouldHandleEmptyModifiersAndAnnotations() {
        FieldInfo field = FieldInfo.builder()
                .name("field")
                .type("Object")
                .build();

        assertThat(field.getModifiers()).isEmpty();
        assertThat(field.getAnnotations()).isEmpty();
        assertThat(field.getInitializer()).isNull();
        assertThat(field.getJavadoc()).isNull();
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        FieldInfo field1 = FieldInfo.builder()
                .name("field")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        FieldInfo field2 = FieldInfo.builder()
                .name("field")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        FieldInfo differentField = FieldInfo.builder()
                .name("other")
                .type("String")
                .modifiers(Set.of(Modifier.PRIVATE))
                .build();

        assertThat(field1).isEqualTo(field2);
        assertThat(field1.hashCode()).isEqualTo(field2.hashCode());
        assertThat(field1).isNotEqualTo(differentField);
    }

    @Test
    @DisplayName("Should throw when name is null")
    void shouldThrowWhenNameIsNull() {
        assertThatThrownBy(() -> FieldInfo.builder()
                .type("String")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("name");
    }

    @Test
    @DisplayName("Should throw when type is null")
    void shouldThrowWhenTypeIsNull() {
        assertThatThrownBy(() -> FieldInfo.builder()
                .name("field")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("type");
    }
}
