package io.javasage.core.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FileUtils}.
 */
class FileUtilsTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should read string from file")
    void shouldReadStringFromFile() throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        String content = "Hello, World!";
        Files.writeString(testFile, content);

        String result = FileUtils.readString(testFile);

        assertThat(result).isEqualTo(content);
    }

    @Test
    @DisplayName("Should write string to file")
    void shouldWriteStringToFile() throws IOException {
        Path testFile = tempDir.resolve("output.txt");
        String content = "Test content";

        FileUtils.writeString(testFile, content);

        assertThat(Files.readString(testFile)).isEqualTo(content);
    }

    @Test
    @DisplayName("Should find Java files in directory")
    void shouldFindJavaFilesInDirectory() throws IOException {
        // Create test directory structure
        Path srcDir = tempDir.resolve("src");
        Files.createDirectories(srcDir);
        Files.writeString(srcDir.resolve("Test.java"), "public class Test {}");
        Files.writeString(srcDir.resolve("Other.java"), "public class Other {}");
        Files.writeString(srcDir.resolve("readme.txt"), "Not a Java file");

        List<Path> javaFiles = FileUtils.findJavaFiles(srcDir);

        assertThat(javaFiles).hasSize(2);
        assertThat(javaFiles).allMatch(p -> p.toString().endsWith(".java"));
    }

    @Test
    @DisplayName("Should get file extension correctly")
    void shouldGetFileExtensionCorrectly() {
        assertThat(FileUtils.getExtension(Path.of("Test.java"))).isEqualTo("java");
        assertThat(FileUtils.getExtension(Path.of("file.tar.gz"))).isEqualTo("gz");
        assertThat(FileUtils.getExtension(Path.of("noextension"))).isEmpty();
    }

    @Test
    @DisplayName("Should get filename without extension")
    void shouldGetFilenameWithoutExtension() {
        assertThat(FileUtils.getNameWithoutExtension(Path.of("Test.java"))).isEqualTo("Test");
        assertThat(FileUtils.getNameWithoutExtension(Path.of("file.tar.gz"))).isEqualTo("file.tar");
        assertThat(FileUtils.getNameWithoutExtension(Path.of("noextension"))).isEqualTo("noextension");
    }

    @Test
    @DisplayName("Should identify Java file correctly")
    void shouldIdentifyJavaFileCorrectly() throws IOException {
        Path javaFile = tempDir.resolve("Test.java");
        Path textFile = tempDir.resolve("readme.txt");
        Files.writeString(javaFile, "public class Test {}");
        Files.writeString(textFile, "Not a Java file");

        assertThat(FileUtils.isJavaFile(javaFile)).isTrue();
        assertThat(FileUtils.isJavaFile(textFile)).isFalse();
    }

    @Test
    @DisplayName("Should format file size correctly")
    void shouldFormatFileSizeCorrectly() {
        assertThat(FileUtils.formatFileSize(500)).isEqualTo("500 B");
        assertThat(FileUtils.formatFileSize(1024)).isEqualTo("1.0 KB");
        assertThat(FileUtils.formatFileSize(1024 * 1024)).isEqualTo("1.0 MB");
        assertThat(FileUtils.formatFileSize(1024L * 1024 * 1024)).isEqualTo("1.0 GB");
    }

    @Test
    @DisplayName("Should delete directory recursively")
    void shouldDeleteDirectoryRecursively() throws IOException {
        Path subDir = tempDir.resolve("to-delete/subdir");
        Files.createDirectories(subDir);
        Files.writeString(subDir.resolve("file.txt"), "content");
        Files.writeString(tempDir.resolve("to-delete/root.txt"), "content");

        Path toDelete = tempDir.resolve("to-delete");
        FileUtils.deleteRecursively(toDelete);

        assertThat(Files.exists(toDelete)).isFalse();
    }
}
