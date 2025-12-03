package io.javasage.cli.converter;

import picocli.CommandLine.ITypeConverter;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Picocli type converter for Path objects.
 *
 * <p>Handles conversion from string arguments to Path objects,
 * including expansion of ~ for home directory.
 *
 * <p>Security: Validates paths to prevent path injection attacks.
 *
 * @since 1.0.0
 */
public class PathConverter implements ITypeConverter<Path> {

    // Maximum path length to prevent DoS via extremely long paths
    private static final int MAX_PATH_LENGTH = 4096;

    // Characters that are suspicious in paths (null bytes, etc.)
    private static final String FORBIDDEN_CHARS = "\0";

    @Override
    public Path convert(String value) throws Exception {
        if (value == null || value.isEmpty()) {
            return null;
        }

        // Security: Reject excessively long paths
        if (value.length() > MAX_PATH_LENGTH) {
            throw new InvalidPathException(value, "Path exceeds maximum length of " + MAX_PATH_LENGTH);
        }

        // Security: Reject paths with null bytes or other forbidden characters
        for (char c : FORBIDDEN_CHARS.toCharArray()) {
            if (value.indexOf(c) >= 0) {
                throw new InvalidPathException(value, "Path contains forbidden character");
            }
        }

        // Expand ~ to user home directory
        if (value.startsWith("~")) {
            String home = System.getProperty("user.home");
            if (home != null) {
                value = home + value.substring(1);
            }
        }

        // Handle relative paths
        Path path = Paths.get(value);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path);
        }

        // Normalize to resolve . and .. components
        path = path.normalize();

        // Security: Validate the path is actually valid after normalization
        path.toAbsolutePath();

        return path;
    }
}
