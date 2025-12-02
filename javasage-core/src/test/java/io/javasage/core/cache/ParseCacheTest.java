package io.javasage.core.cache;

import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ParseCache}.
 */
class ParseCacheTest {

    private ParseCache cache;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        cache = new ParseCache();
    }

    @Test
    @DisplayName("Should return null for uncached file")
    void shouldReturnNullForUncachedFile() throws IOException {
        Path file = createTempJavaFile("Test.java", "public class Test {}");

        List<ClassInfo> result = cache.get(file);

        assertThat(result).isNull();
        assertThat(cache.getMissCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return cached classes for valid cache entry")
    void shouldReturnCachedClassesForValidEntry() throws IOException {
        Path file = createTempJavaFile("Test.java", "public class Test {}");
        List<ClassInfo> classes = List.of(createClassInfo("Test"));

        cache.put(file, classes);
        List<ClassInfo> result = cache.get(file);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Test");
        assertThat(cache.getHitCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should invalidate cache when file is modified")
    void shouldInvalidateCacheWhenFileModified() throws IOException, InterruptedException {
        Path file = createTempJavaFile("Test.java", "public class Test {}");
        List<ClassInfo> classes = List.of(createClassInfo("Test"));

        cache.put(file, classes);
        assertThat(cache.get(file)).isNotNull();

        // Modify file content (need to wait a bit for timestamp to change)
        Thread.sleep(100);
        Files.writeString(file, "public class Test { int x; }");

        List<ClassInfo> result = cache.get(file);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should track cache statistics")
    void shouldTrackCacheStatistics() throws IOException {
        Path file1 = createTempJavaFile("Test1.java", "public class Test1 {}");
        Path file2 = createTempJavaFile("Test2.java", "public class Test2 {}");

        cache.put(file1, List.of(createClassInfo("Test1")));

        cache.get(file1); // hit
        cache.get(file1); // hit
        cache.get(file2); // miss

        assertThat(cache.getHitCount()).isEqualTo(2);
        assertThat(cache.getMissCount()).isEqualTo(1);
        assertThat(cache.getHitRate()).isCloseTo(66.67, org.assertj.core.data.Offset.offset(0.1));
    }

    @Test
    @DisplayName("Should return correct cache size")
    void shouldReturnCorrectCacheSize() throws IOException {
        assertThat(cache.size()).isZero();

        Path file1 = createTempJavaFile("Test1.java", "public class Test1 {}");
        Path file2 = createTempJavaFile("Test2.java", "public class Test2 {}");

        cache.put(file1, List.of(createClassInfo("Test1")));
        assertThat(cache.size()).isEqualTo(1);

        cache.put(file2, List.of(createClassInfo("Test2")));
        assertThat(cache.size()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should clear cache")
    void shouldClearCache() throws IOException {
        Path file = createTempJavaFile("Test.java", "public class Test {}");
        cache.put(file, List.of(createClassInfo("Test")));

        cache.clear();

        assertThat(cache.size()).isZero();
        assertThat(cache.getHitCount()).isZero();
        assertThat(cache.getMissCount()).isZero();
    }

    @Test
    @DisplayName("Should invalidate specific file")
    void shouldInvalidateSpecificFile() throws IOException {
        Path file1 = createTempJavaFile("Test1.java", "public class Test1 {}");
        Path file2 = createTempJavaFile("Test2.java", "public class Test2 {}");

        cache.put(file1, List.of(createClassInfo("Test1")));
        cache.put(file2, List.of(createClassInfo("Test2")));

        cache.invalidate(file1);

        assertThat(cache.get(file1)).isNull();
        assertThat(cache.get(file2)).isNotNull();
    }

    @Test
    @DisplayName("Should check if file is cached")
    void shouldCheckIfFileIsCached() throws IOException {
        Path cached = createTempJavaFile("Cached.java", "public class Cached {}");
        Path notCached = createTempJavaFile("NotCached.java", "public class NotCached {}");

        cache.put(cached, List.of(createClassInfo("Cached")));

        assertThat(cache.isCached(cached)).isTrue();
        assertThat(cache.isCached(notCached)).isFalse();
    }

    @Test
    @DisplayName("Should provide statistics string")
    void shouldProvideStatisticsString() throws IOException {
        Path file = createTempJavaFile("Test.java", "public class Test {}");
        cache.put(file, List.of(createClassInfo("Test")));
        cache.get(file);

        String stats = cache.getStatistics();

        assertThat(stats).contains("entries=1");
        assertThat(stats).contains("hits=1");
        assertThat(stats).contains("hitRate=");
    }

    @Test
    @DisplayName("Should handle deleted files")
    void shouldHandleDeletedFiles() throws IOException {
        Path file = createTempJavaFile("Test.java", "public class Test {}");
        cache.put(file, List.of(createClassInfo("Test")));

        Files.delete(file);

        assertThat(cache.get(file)).isNull();
        assertThat(cache.isCached(file)).isFalse();
    }

    @Test
    @DisplayName("Should work without content hash")
    void shouldWorkWithoutContentHash() throws IOException {
        ParseCache fastCache = new ParseCache(false);
        Path file = createTempJavaFile("Test.java", "public class Test {}");

        fastCache.put(file, List.of(createClassInfo("Test")));
        List<ClassInfo> result = fastCache.get(file);

        assertThat(result).isNotNull();
    }

    private Path createTempJavaFile(String name, String content) throws IOException {
        Path file = tempDir.resolve(name);
        Files.writeString(file, content);
        return file;
    }

    private ClassInfo createClassInfo(String name) {
        return ClassInfo.builder()
                .name(name)
                .qualifiedName("io.test." + name)
                .packageName("io.test")
                .classType(ClassType.CLASS)
                .build();
    }
}
