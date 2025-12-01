package io.javasage.ai.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validates AI service endpoints for security.
 *
 * <p>Ensures that only allowed endpoints are used for AI communication,
 * preventing data exfiltration and unauthorized network access.
 *
 * @since 1.0.0
 */
public class EndpointValidator {

    private static final Logger log = LoggerFactory.getLogger(EndpointValidator.class);

    private static final Set<String> LOCALHOST_ADDRESSES = Set.of(
        "localhost",
        "127.0.0.1",
        "::1",
        "[::1]"
    );

    private static final Pattern IP_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );

    private static final Pattern PRIVATE_IP_PATTERN = Pattern.compile(
        "^(10\\.|172\\.(1[6-9]|2[0-9]|3[01])\\.|192\\.168\\.)"
    );

    private final boolean allowExternalConnections;
    private final List<String> allowedHosts;
    private final List<String> blockedHosts;

    /**
     * Creates a validator with default settings (localhost only).
     */
    public EndpointValidator() {
        this(false, List.of("localhost", "127.0.0.1"), List.of());
    }

    /**
     * Creates a validator with custom settings.
     *
     * @param allowExternalConnections whether to allow external connections
     * @param allowedHosts             list of explicitly allowed hosts
     * @param blockedHosts             list of blocked hosts
     */
    public EndpointValidator(boolean allowExternalConnections,
                             List<String> allowedHosts,
                             List<String> blockedHosts) {
        this.allowExternalConnections = allowExternalConnections;
        this.allowedHosts = allowedHosts;
        this.blockedHosts = blockedHosts;
    }

    /**
     * Validates an endpoint URL.
     *
     * @param endpoint the endpoint URL to validate
     * @return validation result
     */
    public ValidationResult validate(String endpoint) {
        try {
            URI uri = URI.create(endpoint);
            return validate(uri);
        } catch (IllegalArgumentException e) {
            return ValidationResult.invalid("Invalid URL format: " + e.getMessage());
        }
    }

    /**
     * Validates an endpoint URI.
     *
     * @param uri the endpoint URI to validate
     * @return validation result
     */
    public ValidationResult validate(URI uri) {
        String host = uri.getHost();
        int port = uri.getPort();
        String scheme = uri.getScheme();

        // Check scheme
        if (scheme == null || (!scheme.equals("http") && !scheme.equals("https"))) {
            return ValidationResult.invalid("Only HTTP/HTTPS schemes are allowed");
        }

        // Check if host is blocked
        if (isBlocked(host)) {
            return ValidationResult.invalid("Host is blocked: " + host);
        }

        // Check if host is explicitly allowed
        if (isExplicitlyAllowed(host)) {
            log.debug("Endpoint validated (explicitly allowed): {}", uri);
            return ValidationResult.valid();
        }

        // Check localhost
        if (isLocalhost(host)) {
            log.debug("Endpoint validated (localhost): {}", uri);
            return ValidationResult.valid();
        }

        // Check private IP
        if (isPrivateIP(host)) {
            if (allowExternalConnections) {
                log.debug("Endpoint validated (private IP): {}", uri);
                return ValidationResult.valid();
            }
            return ValidationResult.invalid("Private IPs not allowed when external connections disabled");
        }

        // External connection check
        if (!allowExternalConnections) {
            return ValidationResult.invalid("External connections are disabled. Host: " + host);
        }

        log.debug("Endpoint validated (external allowed): {}", uri);
        return ValidationResult.valid();
    }

    /**
     * Checks if an endpoint is safe (localhost or private network).
     *
     * @param endpoint the endpoint to check
     * @return true if the endpoint is considered safe
     */
    public boolean isSafe(String endpoint) {
        try {
            URI uri = URI.create(endpoint);
            String host = uri.getHost();
            return isLocalhost(host) || isPrivateIP(host);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks if a host is localhost.
     *
     * @param host the host to check
     * @return true if localhost
     */
    public boolean isLocalhost(String host) {
        if (host == null) {
            return false;
        }

        String normalized = host.toLowerCase();
        if (LOCALHOST_ADDRESSES.contains(normalized)) {
            return true;
        }

        // Try to resolve and check
        try {
            InetAddress address = InetAddress.getByName(host);
            return address.isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    /**
     * Checks if a host is a private IP address.
     *
     * @param host the host to check
     * @return true if private IP
     */
    public boolean isPrivateIP(String host) {
        if (host == null) {
            return false;
        }

        if (!IP_PATTERN.matcher(host).matches()) {
            return false;
        }

        return PRIVATE_IP_PATTERN.matcher(host).matches();
    }

    private boolean isExplicitlyAllowed(String host) {
        if (host == null) {
            return false;
        }
        String normalized = host.toLowerCase();
        return allowedHosts.stream()
            .anyMatch(allowed -> normalized.equals(allowed.toLowerCase()) ||
                                 normalized.endsWith("." + allowed.toLowerCase()));
    }

    private boolean isBlocked(String host) {
        if (host == null || blockedHosts.isEmpty()) {
            return false;
        }
        String normalized = host.toLowerCase();
        return blockedHosts.stream()
            .anyMatch(blocked -> normalized.equals(blocked.toLowerCase()) ||
                                 normalized.endsWith("." + blocked.toLowerCase()));
    }

    /**
     * Result of endpoint validation.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        /**
         * Creates a valid result.
         *
         * @return valid result
         */
        public static ValidationResult valid() {
            return new ValidationResult(true, "OK");
        }

        /**
         * Creates an invalid result.
         *
         * @param message the error message
         * @return invalid result
         */
        public static ValidationResult invalid(String message) {
            return new ValidationResult(false, message);
        }

        /**
         * Checks if the result is valid.
         *
         * @return true if valid
         */
        public boolean isValid() {
            return valid;
        }

        /**
         * Gets the result message.
         *
         * @return the message
         */
        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return valid ? "Valid" : "Invalid: " + message;
        }
    }
}
