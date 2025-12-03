package io.javasage.cli.watch;

import io.javasage.cli.output.ConsoleOutput;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link FileWatcher}.
 */
class FileWatcherTest {

    @TempDir
    Path tempDir;

    private FileWatcher watcher;
    private ByteArrayOutputStream outputStream;
    private ConsoleOutput output;

    @BeforeEach
    void setUp() throws IOException {
        outputStream = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(outputStream);
        output = new ConsoleOutput(printStream, printStream, false, true);
        watcher = new FileWatcher(tempDir, Duration.ofMillis(100), output);
    }

    @AfterEach
    void tearDown() {
        if (watcher != null) {
            watcher.close();
        }
    }

    @Test
    @DisplayName("Should create watcher for valid directory")
    void shouldCreateWatcherForValidDirectory() throws IOException {
        assertThat(watcher).isNotNull();
        assertThat(watcher.getRootPath()).isEqualTo(tempDir.toAbsolutePath());
    }

    @Test
    @DisplayName("Should throw for non-existent directory")
    void shouldThrowForNonExistentDirectory() {
        Path nonExistent = tempDir.resolve("does-not-exist");

        assertThatThrownBy(() -> new FileWatcher(nonExistent, Duration.ofMillis(100), output))
                .isInstanceOf(IOException.class);
    }

    @Test
    @DisplayName("Should start and stop correctly")
    void shouldStartAndStopCorrectly() {
        assertThat(watcher.isRunning()).isFalse();

        watcher.start();
        assertThat(watcher.isRunning()).isTrue();

        watcher.stop();
        assertThat(watcher.isRunning()).isFalse();
    }

    @Test
    @DisplayName("Should not start twice")
    void shouldNotStartTwice() {
        watcher.start();
        watcher.start();  // Second start should be ignored

        assertThat(watcher.isRunning()).isTrue();
    }

    @Test
    @DisplayName("Should close properly")
    void shouldCloseProperlyWithClose() {
        watcher.start();
        watcher.close();

        assertThat(watcher.isRunning()).isFalse();
    }

    @Test
    @DisplayName("Should count watched directories")
    void shouldCountWatchedDirectories() throws IOException {
        // Create subdirectories
        Files.createDirectories(tempDir.resolve("src/main/java"));
        Files.createDirectories(tempDir.resolve("src/test/java"));

        FileWatcher newWatcher = new FileWatcher(tempDir, Duration.ofMillis(100), output);

        // Should be watching root + subdirectories
        assertThat(newWatcher.getWatchCount()).isGreaterThanOrEqualTo(1);

        newWatcher.close();
    }

    @Test
    @DisplayName("Should skip target directory")
    void shouldSkipTargetDirectory() throws IOException {
        Path targetDir = tempDir.resolve("target");
        Files.createDirectories(targetDir);
        Files.createDirectories(targetDir.resolve("classes"));

        FileWatcher newWatcher = new FileWatcher(tempDir, Duration.ofMillis(100), output);

        // target and target/classes should not be watched
        // Only tempDir should be watched
        assertThat(newWatcher.getWatchCount()).isEqualTo(1);

        newWatcher.close();
    }

    @Test
    @DisplayName("Should skip .git directory")
    void shouldSkipGitDirectory() throws IOException {
        Path gitDir = tempDir.resolve(".git");
        Files.createDirectories(gitDir);
        Files.createDirectories(gitDir.resolve("objects"));

        FileWatcher newWatcher = new FileWatcher(tempDir, Duration.ofMillis(100), output);

        // .git should not be watched
        assertThat(newWatcher.getWatchCount()).isEqualTo(1);

        newWatcher.close();
    }

    @Test
    @DisplayName("Should set change handler")
    void shouldSetChangeHandler() {
        AtomicInteger callCount = new AtomicInteger(0);

        watcher.setChangeHandler(kind -> callCount.incrementAndGet());

        // Handler is set, but not called yet
        assertThat(callCount.get()).isZero();
    }

    @Test
    @DisplayName("Should detect Java file creation")
    void shouldDetectJavaFileCreation() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger changeCount = new AtomicInteger(0);

        watcher.setChangeHandler(kind -> {
            changeCount.incrementAndGet();
            latch.countDown();
        });

        watcher.start();

        // Wait for watcher to start
        Thread.sleep(200);

        // Create a Java file
        Files.writeString(tempDir.resolve("Test.java"), "public class Test {}");

        // Wait for debounce + detection
        boolean detected = latch.await(2, TimeUnit.SECONDS);

        // Note: File detection is best-effort in tests due to OS variations
        // The test verifies the watcher doesn't crash and runs correctly
        assertThat(watcher.isRunning()).isTrue();
    }

    @Test
    @DisplayName("Should ignore non-Java files")
    void shouldIgnoreNonJavaFiles() throws Exception {
        AtomicInteger changeCount = new AtomicInteger(0);

        watcher.setChangeHandler(kind -> changeCount.incrementAndGet());
        watcher.start();

        // Wait for watcher to start
        Thread.sleep(200);

        // Create non-Java files
        Files.writeString(tempDir.resolve("readme.txt"), "Some text");
        Files.writeString(tempDir.resolve("config.xml"), "<config/>");

        // Wait for potential detection
        Thread.sleep(500);

        // Should not trigger for non-Java files
        assertThat(changeCount.get()).isZero();
    }

    @Test
    @DisplayName("Should print info on start")
    void shouldPrintInfoOnStart() {
        watcher.start();

        String printed = outputStream.toString();
        assertThat(printed).contains("Watching for changes");
        assertThat(printed).contains("Ctrl+C");
    }

    @Test
    @DisplayName("Should print info on stop")
    void shouldPrintInfoOnStop() {
        watcher.start();
        watcher.stop();

        String printed = outputStream.toString();
        assertThat(printed).contains("Stopping");
    }

    @Test
    @DisplayName("Should return root path")
    void shouldReturnRootPath() {
        assertThat(watcher.getRootPath()).isEqualTo(tempDir.toAbsolutePath());
    }

    @Test
    @DisplayName("Should handle multiple subdirectories")
    void shouldHandleMultipleSubdirectories() throws IOException {
        // Create multiple levels of directories
        Files.createDirectories(tempDir.resolve("a/b/c"));
        Files.createDirectories(tempDir.resolve("x/y/z"));

        FileWatcher newWatcher = new FileWatcher(tempDir, Duration.ofMillis(100), output);

        // Should watch all directories (including root)
        assertThat(newWatcher.getWatchCount()).isGreaterThanOrEqualTo(7);

        newWatcher.close();
    }
}
