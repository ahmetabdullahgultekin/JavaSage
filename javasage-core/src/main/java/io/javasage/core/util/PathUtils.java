package io.javasage.core.util;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

/**
 * Utility methods for path operations.
 *
 * <p>This class provides common path operations and normalizations
 * used throughout JavaSage.
 *
 * @since 1.0.0
 */
public final class PathUtils {

    private static final Pattern PACKAGE_SEPARATOR = Pattern.compile("[./\\\\]");

    private PathUtils() {
        // Utility class
    }

    /**
     * Converts a package name to a relative file path.
     *
     * @param packageName the package name (e.g., "io.javasage.core")
     * @return the relative path (e.g., "io/javasage/core")
     */
    public static Path packageToPath(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return Path.of("");
        }
        return Path.of(packageName.replace('.', '/'));
    }

    /**
     * Converts a file path to a package name.
     *
     * @param path the relative path (e.g., "io/javasage/core")
     * @return the package name (e.g., "io.javasage.core")
     */
    public static String pathToPackage(Path path) {
        if (path == null) {
            return "";
        }
        return path.toString().replace('/', '.').replace('\\', '.');
    }

    /**
     * Gets the package name from a Java file path.
     *
     * @param javaFilePath the path to a Java file
     * @param sourceRoot   the source root directory
     * @return the package name, or empty string if in default package
     */
    public static String getPackageFromPath(Path javaFilePath, Path sourceRoot) {
        Path relativePath = sourceRoot.relativize(javaFilePath).getParent();
        if (relativePath == null) {
            return "";
        }
        return pathToPackage(relativePath);
    }

    /**
     * Normalizes a path string, handling platform differences.
     *
     * @param pathString the path string
     * @return the normalized path
     */
    public static Path normalize(String pathString) {
        if (pathString == null || pathString.isEmpty()) {
            return Path.of("");
        }
        return Paths.get(pathString).normalize();
    }

    /**
     * Makes a path relative to a base path if possible.
     *
     * @param path     the path to relativize
     * @param basePath the base path
     * @return the relative path, or the original path if not relative to base
     */
    public static Path relativize(Path path, Path basePath) {
        try {
            return basePath.relativize(path);
        } catch (IllegalArgumentException e) {
            return path;
        }
    }

    /**
     * Ensures a path ends with the given extension.
     *
     * @param path      the file path
     * @param extension the extension (with or without leading dot)
     * @return path with the extension
     */
    public static Path ensureExtension(Path path, String extension) {
        String ext = extension.startsWith(".") ? extension : "." + extension;
        String fileName = path.getFileName().toString();

        if (fileName.toLowerCase().endsWith(ext.toLowerCase())) {
            return path;
        }
        return path.resolveSibling(fileName + ext);
    }

    /**
     * Changes the file extension.
     *
     * @param path         the file path
     * @param newExtension the new extension (with or without leading dot)
     * @return path with the new extension
     */
    public static Path changeExtension(Path path, String newExtension) {
        String ext = newExtension.startsWith(".") ? newExtension : "." + newExtension;
        String fileName = path.getFileName().toString();
        int lastDot = fileName.lastIndexOf('.');

        String baseName = lastDot > 0 ? fileName.substring(0, lastDot) : fileName;
        return path.resolveSibling(baseName + ext);
    }

    /**
     * Creates a safe file name from a class name.
     *
     * @param className the class name (may include package)
     * @return a safe file name
     */
    public static String toSafeFileName(String className) {
        return className.replaceAll("[^a-zA-Z0-9.-]", "_");
    }

    /**
     * Checks if a path matches a glob pattern.
     *
     * @param path    the path to check
     * @param pattern the glob pattern
     * @return true if the path matches the pattern
     */
    public static boolean matchesGlob(Path path, String pattern) {
        String regex = globToRegex(pattern);
        String pathString = path.toString().replace('\\', '/');
        return pathString.matches(regex);
    }

    /**
     * Converts a glob pattern to a regex pattern.
     *
     * @param glob the glob pattern
     * @return the regex pattern
     */
    public static String globToRegex(String glob) {
        StringBuilder regex = new StringBuilder("^");

        for (int i = 0; i < glob.length(); i++) {
            char c = glob.charAt(i);
            switch (c) {
                case '*':
                    if (i + 1 < glob.length() && glob.charAt(i + 1) == '*') {
                        regex.append(".*");
                        i++;
                        if (i + 1 < glob.length() && glob.charAt(i + 1) == '/') {
                            i++;
                        }
                    } else {
                        regex.append("[^/]*");
                    }
                    break;
                case '?':
                    regex.append("[^/]");
                    break;
                case '.':
                case '(':
                case ')':
                case '+':
                case '|':
                case '^':
                case '$':
                case '@':
                case '%':
                    regex.append('\\').append(c);
                    break;
                case '\\':
                    regex.append('/');
                    break;
                default:
                    regex.append(c);
            }
        }

        regex.append("$");
        return regex.toString();
    }

    /**
     * Gets the common parent path of two paths.
     *
     * @param path1 the first path
     * @param path2 the second path
     * @return the common parent path
     */
    public static Path getCommonParent(Path path1, Path path2) {
        Path normalized1 = path1.toAbsolutePath().normalize();
        Path normalized2 = path2.toAbsolutePath().normalize();

        Path common = null;
        int minLength = Math.min(normalized1.getNameCount(), normalized2.getNameCount());

        for (int i = 0; i < minLength; i++) {
            if (normalized1.getName(i).equals(normalized2.getName(i))) {
                common = common == null ? normalized1.getRoot().resolve(normalized1.getName(i)) :
                        common.resolve(normalized1.getName(i));
            } else {
                break;
            }
        }

        return common != null ? common : normalized1.getRoot();
    }

    /**
     * Checks if a path is under a base directory.
     *
     * @param path     the path to check
     * @param basePath the base directory
     * @return true if path is under basePath
     */
    public static boolean isUnder(Path path, Path basePath) {
        Path normalizedPath = path.toAbsolutePath().normalize();
        Path normalizedBase = basePath.toAbsolutePath().normalize();
        return normalizedPath.startsWith(normalizedBase);
    }
}
