package io.javasage.cli.command;

import picocli.CommandLine.Command;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.Callable;

/**
 * Command to display version information.
 *
 * @since 1.0.0
 */
@Command(
        name = "version",
        description = "Display JavaSage version information",
        mixinStandardHelpOptions = true
)
public class VersionCommand implements Callable<Integer> {

    private static final String VERSION_RESOURCE = "/version.properties";

    @Override
    public Integer call() {
        Properties props = loadVersionProperties();

        String version = props.getProperty("version", "unknown");
        String buildDate = props.getProperty("build.date", "unknown");
        String gitCommit = props.getProperty("git.commit", "unknown");
        String javaVersion = System.getProperty("java.version");

        System.out.println("JavaSage - AI-Powered Java Code Documentation Tool");
        System.out.println("=".repeat(50));
        System.out.println();
        System.out.println("Version:     " + version);
        System.out.println("Build Date:  " + buildDate);
        System.out.println("Git Commit:  " + gitCommit);
        System.out.println("Java:        " + javaVersion);
        System.out.println();
        System.out.println("Components:");
        System.out.println("  - Core Parser (JavaParser)");
        System.out.println("  - AI Engine (Ollama)");
        System.out.println("  - Diagram Generator (PlantUML/Mermaid)");
        System.out.println("  - Documentation Generator (Markdown/HTML)");
        System.out.println();
        System.out.println("Repository: https://github.com/javasage/javasage");
        System.out.println("License:    Apache 2.0");

        return 0;
    }

    private Properties loadVersionProperties() {
        Properties props = new Properties();
        try (InputStream is = getClass().getResourceAsStream(VERSION_RESOURCE)) {
            if (is != null) {
                props.load(is);
            } else {
                // Default values if resource not found
                props.setProperty("version", "1.0.0-SNAPSHOT");
                props.setProperty("build.date", "development");
                props.setProperty("git.commit", "local");
            }
        } catch (IOException e) {
            props.setProperty("version", "1.0.0-SNAPSHOT");
        }
        return props;
    }
}
