package io.javasage.core.util;

import io.javasage.api.exception.ConfigurationException;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Utility methods for input validation.
 *
 * <p>This class provides validation methods for user input, configuration
 * values, and paths used throughout JavaSage.
 *
 * @since 1.0.0
 */
public final class ValidationUtils {

    private static final Pattern JAVA_IDENTIFIER = Pattern.compile(
            "^[a-zA-Z_$][a-zA-Z0-9_$]*$");

    private static final Pattern PACKAGE_NAME = Pattern.compile(
            "^([a-zA-Z_$][a-zA-Z0-9_$]*)(\\.([a-zA-Z_$][a-zA-Z0-9_$]*))*$");

    private static final Pattern CLASS_NAME = Pattern.compile(
            "^([a-zA-Z_$][a-zA-Z0-9_$]*)(\\.([a-zA-Z_$][a-zA-Z0-9_$]*))*$");

    private static final Set<String> ALLOWED_HOSTS = Set.of(
            "localhost", "127.0.0.1", "::1");

    private ValidationUtils() {
        // Utility class
    }

    /**
     * Validates that an object is not null.
     *
     * @param value   the value to check
     * @param message the error message if null
     * @param <T>     the type of the value
     * @return the value if not null
     * @throws IllegalArgumentException if value is null
     */
    public static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /**
     * Validates that a string is not null or empty.
     *
     * @param value   the string to check
     * @param message the error message if invalid
     * @return the string if valid
     * @throws IllegalArgumentException if string is null or empty
     */
    public static String requireNonEmpty(String value, String message) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /**
     * Validates that a string is not null, empty, or blank.
     *
     * @param value   the string to check
     * @param message the error message if invalid
     * @return the string if valid
     * @throws IllegalArgumentException if string is null, empty, or blank
     */
    public static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /**
     * Validates that a collection is not null or empty.
     *
     * @param collection the collection to check
     * @param message    the error message if invalid
     * @param <T>        the collection type
     * @return the collection if valid
     * @throws IllegalArgumentException if collection is null or empty
     */
    public static <T extends Collection<?>> T requireNonEmpty(T collection, String message) {
        if (collection == null || collection.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return collection;
    }

    /**
     * Validates that a path exists.
     *
     * @param path the path to check
     * @return the path if it exists
     * @throws ConfigurationException if path does not exist
     */
    public static Path requireExists(Path path) {
        if (path == null || !Files.exists(path)) {
            throw new ConfigurationException("Path does not exist: " + path);
        }
        return path;
    }

    /**
     * Validates that a path exists and is a directory.
     *
     * @param path the path to check
     * @return the path if valid
     * @throws ConfigurationException if path is not a directory
     */
    public static Path requireDirectory(Path path) {
        requireExists(path);
        if (!Files.isDirectory(path)) {
            throw new ConfigurationException("Path is not a directory: " + path);
        }
        return path;
    }

    /**
     * Validates that a path exists and is a regular file.
     *
     * @param path the path to check
     * @return the path if valid
     * @throws ConfigurationException if path is not a regular file
     */
    public static Path requireFile(Path path) {
        requireExists(path);
        if (!Files.isRegularFile(path)) {
            throw new ConfigurationException("Path is not a file: " + path);
        }
        return path;
    }

    /**
     * Validates that a path is a Java source file.
     *
     * @param path the path to check
     * @return the path if valid
     * @throws ConfigurationException if path is not a Java file
     */
    public static Path requireJavaFile(Path path) {
        requireFile(path);
        if (!path.getFileName().toString().endsWith(".java")) {
            throw new ConfigurationException("Path is not a Java file: " + path);
        }
        return path;
    }

    /**
     * Validates that a string is a valid Java identifier.
     *
     * @param identifier the identifier to check
     * @return true if valid
     */
    public static boolean isValidJavaIdentifier(String identifier) {
        return identifier != null && JAVA_IDENTIFIER.matcher(identifier).matches();
    }

    /**
     * Validates that a string is a valid Java package name.
     *
     * @param packageName the package name to check
     * @return true if valid
     */
    public static boolean isValidPackageName(String packageName) {
        return packageName != null && (packageName.isEmpty() ||
                PACKAGE_NAME.matcher(packageName).matches());
    }

    /**
     * Validates that a string is a valid Java class name.
     *
     * @param className the class name to check
     * @return true if valid
     */
    public static boolean isValidClassName(String className) {
        return className != null && CLASS_NAME.matcher(className).matches();
    }

    /**
     * Validates that a URL is in the allowed hosts list.
     *
     * @param url          the URL to check
     * @param allowedHosts set of allowed hosts
     * @return true if the URL's host is allowed
     */
    public static boolean isAllowedHost(String url, Set<String> allowedHosts) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            return host != null && allowedHosts.contains(host);
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /**
     * Validates that a URL is a localhost URL.
     *
     * @param url the URL to check
     * @return true if the URL points to localhost
     */
    public static boolean isLocalhost(String url) {
        return isAllowedHost(url, ALLOWED_HOSTS);
    }

    /**
     * Validates that a port number is valid.
     *
     * @param port the port number
     * @return true if port is valid (1-65535)
     */
    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }

    /**
     * Validates that a number is in a range.
     *
     * @param value the value to check
     * @param min   the minimum value (inclusive)
     * @param max   the maximum value (inclusive)
     * @return true if value is in range
     */
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    /**
     * Validates that a number is positive.
     *
     * @param value   the value to check
     * @param message the error message if invalid
     * @return the value if positive
     * @throws IllegalArgumentException if value is not positive
     */
    public static int requirePositive(int value, String message) {
        if (value <= 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /**
     * Validates that a number is non-negative.
     *
     * @param value   the value to check
     * @param message the error message if invalid
     * @return the value if non-negative
     * @throws IllegalArgumentException if value is negative
     */
    public static int requireNonNegative(int value, String message) {
        if (value < 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    /**
     * Validates a Java version number.
     *
     * @param version the version number (e.g., 8, 11, 17, 21)
     * @return true if version is supported
     */
    public static boolean isValidJavaVersion(int version) {
        return version >= 8 && version <= 23;
    }

    /**
     * Sanitizes a string for use in file names.
     *
     * @param input the input string
     * @return a sanitized string safe for file names
     */
    public static String sanitizeFileName(String input) {
        if (input == null) {
            return "unnamed";
        }
        return input.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    /**
     * Sanitizes a string for use in HTML.
     *
     * @param input the input string
     * @return HTML-escaped string
     */
    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
