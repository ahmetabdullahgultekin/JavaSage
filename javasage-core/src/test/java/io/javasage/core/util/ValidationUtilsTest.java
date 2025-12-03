package io.javasage.core.util;

import io.javasage.api.exception.ConfigurationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link ValidationUtils}.
 */
class ValidationUtilsTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should validate existing directory")
    void shouldValidateExistingDirectory() throws IOException {
        Path existingDir = tempDir.resolve("existing");
        Files.createDirectories(existingDir);

        // Should not throw
        ValidationUtils.requireExistingDirectory(existingDir, "test");
    }

    @Test
    @DisplayName("Should throw for non-existing directory")
    void shouldThrowForNonExistingDirectory() {
        Path nonExisting = tempDir.resolve("non-existing");

        assertThatThrownBy(() -> ValidationUtils.requireExistingDirectory(nonExisting, "source"))
                .isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("source");
    }

    @Test
    @DisplayName("Should validate non-blank string")
    void shouldValidateNonBlankString() {
        // Should not throw
        String result = ValidationUtils.requireNonBlank("valid", "parameter");
        assertThat(result).isEqualTo("valid");
    }

    @Test
    @DisplayName("Should throw for blank string")
    void shouldThrowForBlankString() {
        assertThatThrownBy(() -> ValidationUtils.requireNonBlank("", "name"))
                .isInstanceOf(ConfigurationException.class)
                .hasMessageContaining("name");

        assertThatThrownBy(() -> ValidationUtils.requireNonBlank("   ", "name"))
                .isInstanceOf(ConfigurationException.class);
    }

    @Test
    @DisplayName("Should validate positive integer")
    void shouldValidatePositiveInteger() {
        int result = ValidationUtils.requirePositive(5, "count");
        assertThat(result).isEqualTo(5);
    }

    @Test
    @DisplayName("Should throw for non-positive integer")
    void shouldThrowForNonPositiveInteger() {
        assertThatThrownBy(() -> ValidationUtils.requirePositive(0, "count"))
                .isInstanceOf(ConfigurationException.class);

        assertThatThrownBy(() -> ValidationUtils.requirePositive(-1, "count"))
                .isInstanceOf(ConfigurationException.class);
    }

    @Test
    @DisplayName("Should validate value in range")
    void shouldValidateValueInRange() {
        int result = ValidationUtils.requireInRange(5, 1, 10, "value");
        assertThat(result).isEqualTo(5);
    }

    @Test
    @DisplayName("Should throw for value out of range")
    void shouldThrowForValueOutOfRange() {
        assertThatThrownBy(() -> ValidationUtils.requireInRange(15, 1, 10, "value"))
                .isInstanceOf(ConfigurationException.class);

        assertThatThrownBy(() -> ValidationUtils.requireInRange(0, 1, 10, "value"))
                .isInstanceOf(ConfigurationException.class);
    }

    @Test
    @DisplayName("Should validate Java identifier")
    void shouldValidateJavaIdentifier() {
        assertThat(ValidationUtils.isValidJavaIdentifier("MyClass")).isTrue();
        assertThat(ValidationUtils.isValidJavaIdentifier("_private")).isTrue();
        assertThat(ValidationUtils.isValidJavaIdentifier("$variable")).isTrue();
        assertThat(ValidationUtils.isValidJavaIdentifier("camelCase123")).isTrue();
    }

    @Test
    @DisplayName("Should reject invalid Java identifier")
    void shouldRejectInvalidJavaIdentifier() {
        assertThat(ValidationUtils.isValidJavaIdentifier("123class")).isFalse();
        assertThat(ValidationUtils.isValidJavaIdentifier("my-class")).isFalse();
        assertThat(ValidationUtils.isValidJavaIdentifier("class")).isFalse(); // reserved word
        assertThat(ValidationUtils.isValidJavaIdentifier("")).isFalse();
        assertThat(ValidationUtils.isValidJavaIdentifier(null)).isFalse();
    }
}
