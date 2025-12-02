package io.javasage.cli.watch;

import io.javasage.cli.output.ConsoleOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Watches for file system changes and triggers callbacks.
 *
 * <p>This service monitors a directory tree for changes to Java files
 * and triggers documentation regeneration when changes are detected.
 * It includes debouncing to avoid excessive regeneration during rapid changes.
 *
 * @since 1.0.0
 */
public class FileWatcher implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(FileWatcher.class);

    private final Path rootPath;
    private final WatchService watchService;
    private final Map<WatchKey, Path> watchKeys;
    private final ExecutorService executor;
    private final ScheduledExecutorService scheduler;
    private final AtomicBoolean running;
    private final Duration debounceDelay;
    private final ConsoleOutput output;

    private Consumer<WatchEvent.Kind<?>> changeHandler;
    private Instant lastEventTime;
    private volatile boolean pendingRebuild;

    /**
     * Creates a FileWatcher with default settings.
     *
     * @param rootPath the root directory to watch
     * @throws IOException if watch service creation fails
     */
    public FileWatcher(Path rootPath) throws IOException {
        this(rootPath, Duration.ofMillis(500), new ConsoleOutput());
    }

    /**
     * Creates a FileWatcher with custom settings.
     *
     * @param rootPath      the root directory to watch
     * @param debounceDelay delay before triggering rebuild after changes
     * @param output        console output for messages
     * @throws IOException if watch service creation fails
     */
    public FileWatcher(Path rootPath, Duration debounceDelay, ConsoleOutput output) throws IOException {
        this.rootPath = rootPath.toAbsolutePath();
        this.watchService = FileSystems.getDefault().newWatchService();
        this.watchKeys = new HashMap<>();
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "FileWatcher");
            t.setDaemon(true);
            return t;
        });
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "FileWatcher-Scheduler");
            t.setDaemon(true);
            return t;
        });
        this.running = new AtomicBoolean(false);
        this.debounceDelay = debounceDelay;
        this.output = output;
        this.lastEventTime = Instant.now();
        this.pendingRebuild = false;

        registerAll(this.rootPath);
    }

    /**
     * Sets the handler to call when changes are detected.
     *
     * @param handler the change handler
     */
    public void setChangeHandler(Consumer<WatchEvent.Kind<?>> handler) {
        this.changeHandler = handler;
    }

    /**
     * Starts watching for changes.
     */
    public void start() {
        if (running.compareAndSet(false, true)) {
            output.info("Watching for changes in: " + rootPath);
            output.info("Press Ctrl+C to stop");
            output.blank();

            executor.submit(this::watchLoop);
            startDebounceScheduler();
        }
    }

    /**
     * Stops watching for changes.
     */
    public void stop() {
        if (running.compareAndSet(true, false)) {
            output.info("Stopping file watcher...");
        }
    }

    /**
     * Checks if the watcher is running.
     *
     * @return true if running
     */
    public boolean isRunning() {
        return running.get();
    }

    @Override
    public void close() {
        stop();
        executor.shutdown();
        scheduler.shutdown();
        try {
            watchService.close();
        } catch (IOException e) {
            log.warn("Error closing watch service: {}", e.getMessage());
        }
    }

    private void registerAll(Path start) throws IOException {
        Files.walkFileTree(start, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                // Skip common directories that shouldn't be watched
                String name = dir.getFileName().toString();
                if (name.equals("target") || name.equals("build") || name.equals(".git") ||
                    name.equals("node_modules") || name.equals(".idea")) {
                    return FileVisitResult.SKIP_SUBTREE;
                }

                register(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void register(Path dir) throws IOException {
        WatchKey key = dir.register(watchService,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_DELETE,
                StandardWatchEventKinds.ENTRY_MODIFY);
        watchKeys.put(key, dir);
        log.debug("Registered watch for: {}", dir);
    }

    private void watchLoop() {
        while (running.get()) {
            WatchKey key;
            try {
                key = watchService.poll(100, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            if (key == null) {
                continue;
            }

            Path dir = watchKeys.get(key);
            if (dir == null) {
                key.cancel();
                continue;
            }

            for (WatchEvent<?> event : key.pollEvents()) {
                WatchEvent.Kind<?> kind = event.kind();

                if (kind == StandardWatchEventKinds.OVERFLOW) {
                    continue;
                }

                @SuppressWarnings("unchecked")
                WatchEvent<Path> ev = (WatchEvent<Path>) event;
                Path name = ev.context();
                Path child = dir.resolve(name);

                // Handle new directories
                if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                    try {
                        if (Files.isDirectory(child)) {
                            registerAll(child);
                        }
                    } catch (IOException e) {
                        log.warn("Error registering new directory: {}", e.getMessage());
                    }
                }

                // Only react to Java file changes
                if (isJavaFile(child)) {
                    handleFileChange(kind, child);
                }
            }

            boolean valid = key.reset();
            if (!valid) {
                watchKeys.remove(key);
                if (watchKeys.isEmpty()) {
                    break;
                }
            }
        }
    }

    private boolean isJavaFile(Path path) {
        String name = path.getFileName().toString();
        return name.endsWith(".java");
    }

    private void handleFileChange(WatchEvent.Kind<?> kind, Path path) {
        String eventType = kind == StandardWatchEventKinds.ENTRY_CREATE ? "Created" :
                          kind == StandardWatchEventKinds.ENTRY_DELETE ? "Deleted" : "Modified";

        output.debug(eventType + ": " + rootPath.relativize(path));

        lastEventTime = Instant.now();
        pendingRebuild = true;
    }

    private void startDebounceScheduler() {
        scheduler.scheduleAtFixedRate(() -> {
            if (pendingRebuild) {
                Duration sinceLastEvent = Duration.between(lastEventTime, Instant.now());
                if (sinceLastEvent.compareTo(debounceDelay) >= 0) {
                    pendingRebuild = false;
                    triggerRebuild();
                }
            }
        }, 100, 100, TimeUnit.MILLISECONDS);
    }

    private void triggerRebuild() {
        output.blank();
        output.info("Changes detected, rebuilding...");

        if (changeHandler != null) {
            try {
                changeHandler.accept(StandardWatchEventKinds.ENTRY_MODIFY);
                output.success("Rebuild complete");
            } catch (Exception e) {
                output.error("Rebuild failed: " + e.getMessage());
                log.error("Rebuild failed", e);
            }
        }
    }

    /**
     * Gets the root path being watched.
     *
     * @return the root path
     */
    public Path getRootPath() {
        return rootPath;
    }

    /**
     * Gets the number of directories being watched.
     *
     * @return the watch count
     */
    public int getWatchCount() {
        return watchKeys.size();
    }
}
