package io.javasage.ai;

import io.javasage.ai.security.EndpointValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link EndpointValidator}.
 */
class EndpointValidatorTest {

    @Test
    @DisplayName("Should accept localhost endpoints")
    void shouldAcceptLocalhostEndpoints() {
        EndpointValidator validator = new EndpointValidator(Set.of("localhost", "127.0.0.1"));

        assertThat(validator.isValid("http://localhost:11434")).isTrue();
        assertThat(validator.isValid("http://127.0.0.1:11434")).isTrue();
        assertThat(validator.isValid("http://localhost:8080/api")).isTrue();
    }

    @Test
    @DisplayName("Should reject external endpoints when not allowed")
    void shouldRejectExternalEndpointsWhenNotAllowed() {
        EndpointValidator validator = new EndpointValidator(Set.of("localhost"));

        assertThat(validator.isValid("http://external.com:11434")).isFalse();
        assertThat(validator.isValid("http://192.168.1.100:11434")).isFalse();
    }

    @Test
    @DisplayName("Should accept allowed custom hosts")
    void shouldAcceptAllowedCustomHosts() {
        EndpointValidator validator = new EndpointValidator(
                Set.of("localhost", "ollama.internal", "192.168.1.100")
        );

        assertThat(validator.isValid("http://ollama.internal:11434")).isTrue();
        assertThat(validator.isValid("http://192.168.1.100:11434")).isTrue();
    }

    @Test
    @DisplayName("Should reject malformed URLs")
    void shouldRejectMalformedUrls() {
        EndpointValidator validator = new EndpointValidator(Set.of("localhost"));

        assertThat(validator.isValid("not-a-url")).isFalse();
        assertThat(validator.isValid("")).isFalse();
        assertThat(validator.isValid(null)).isFalse();
    }

    @Test
    @DisplayName("Should validate and return sanitized URL")
    void shouldValidateAndReturnSanitizedUrl() {
        EndpointValidator validator = new EndpointValidator(Set.of("localhost"));

        String sanitized = validator.validateAndSanitize("http://localhost:11434/api/generate");
        assertThat(sanitized).isEqualTo("http://localhost:11434/api/generate");
    }

    @Test
    @DisplayName("Should throw for invalid endpoint during validation")
    void shouldThrowForInvalidEndpointDuringValidation() {
        EndpointValidator validator = new EndpointValidator(Set.of("localhost"));

        assertThatThrownBy(() -> validator.validateAndSanitize("http://external.com:11434"))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    @DisplayName("Should handle HTTPS endpoints")
    void shouldHandleHttpsEndpoints() {
        EndpointValidator validator = new EndpointValidator(Set.of("localhost", "secure.local"));

        assertThat(validator.isValid("https://localhost:11434")).isTrue();
        assertThat(validator.isValid("https://secure.local:443")).isTrue();
    }

    @Test
    @DisplayName("Should handle IPv6 localhost")
    void shouldHandleIpv6Localhost() {
        EndpointValidator validator = new EndpointValidator(Set.of("localhost", "::1", "[::1]"));

        assertThat(validator.isValid("http://[::1]:11434")).isTrue();
    }
}
