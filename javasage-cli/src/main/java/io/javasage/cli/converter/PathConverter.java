package io.javasage.cli.converter;

import picocli.CommandLine.ITypeConverter;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Picocli type converter for Path objects.
 *
 * <p>Handles conversion from string arguments to Path objects,
 * including expansion of ~ for home directory.
 *
 * @since 1.0.0
 */
public class PathConverter implements ITypeConverter<Path> {

    @Override
    public Path convert(String value) throws Exception {
        if (value == null || value.isEmpty()) {
            return null;
        }

        // Expand ~ to user home directory
        if (value.startsWith("~")) {
            String home = System.getProperty("user.home");
            value = home + value.substring(1);
        }

        // Handle relative paths
        Path path = Paths.get(value);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path);
        }

        return path.normalize();
    }
}
