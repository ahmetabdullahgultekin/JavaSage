package io.javasage.core.plugin;

import io.javasage.core.rule.RuleEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link PluginManager}.
 */
class PluginManagerTest {

    @TempDir
    Path tempDir;

    private PluginManager manager;
    private RuleEngine ruleEngine;

    @BeforeEach
    void setUp() {
        ruleEngine = new RuleEngine();
        manager = new PluginManager(
                ruleEngine,
                tempDir.resolve("plugins"),
                tempDir.resolve("data")
        );
    }

    @Test
    @DisplayName("Should create plugin manager")
    void shouldCreatePluginManager() {
        assertThat(manager).isNotNull();
        assertThat(manager.getPlugins()).isEmpty();
    }

    @Test
    @DisplayName("Should load plugin successfully")
    void shouldLoadPluginSuccessfully() {
        Plugin testPlugin = createTestPlugin("test-plugin", "Test Plugin");

        boolean loaded = manager.loadPlugin(testPlugin);

        assertThat(loaded).isTrue();
        assertThat(manager.getPlugin("test-plugin")).isEqualTo(testPlugin);
        assertThat(manager.getPluginState("test-plugin")).isEqualTo(Plugin.PluginState.ACTIVE);
    }

    @Test
    @DisplayName("Should not load duplicate plugin")
    void shouldNotLoadDuplicatePlugin() {
        Plugin testPlugin = createTestPlugin("test-plugin", "Test Plugin");

        manager.loadPlugin(testPlugin);
        boolean loadedAgain = manager.loadPlugin(testPlugin);

        assertThat(loadedAgain).isFalse();
        assertThat(manager.getPlugins()).hasSize(1);
    }

    @Test
    @DisplayName("Should unload plugin")
    void shouldUnloadPlugin() {
        Plugin testPlugin = createTestPlugin("test-plugin", "Test Plugin");
        manager.loadPlugin(testPlugin);

        boolean unloaded = manager.unloadPlugin("test-plugin");

        assertThat(unloaded).isTrue();
        assertThat(manager.getPlugin("test-plugin")).isNull();
        assertThat(manager.getPluginState("test-plugin")).isEqualTo(Plugin.PluginState.STOPPED);
    }

    @Test
    @DisplayName("Should return false when unloading non-existent plugin")
    void shouldReturnFalseWhenUnloadingNonExistentPlugin() {
        boolean unloaded = manager.unloadPlugin("non-existent");

        assertThat(unloaded).isFalse();
    }

    @Test
    @DisplayName("Should get all plugins")
    void shouldGetAllPlugins() {
        manager.loadPlugin(createTestPlugin("plugin-1", "Plugin 1"));
        manager.loadPlugin(createTestPlugin("plugin-2", "Plugin 2"));

        assertThat(manager.getPlugins()).hasSize(2);
    }

    @Test
    @DisplayName("Should mark failed plugins")
    void shouldMarkFailedPlugins() {
        Plugin failingPlugin = new Plugin() {
            @Override public String getId() { return "failing-plugin"; }
            @Override public String getName() { return "Failing Plugin"; }
            @Override public String getVersion() { return "1.0.0"; }
            @Override public String getDescription() { return "Always fails"; }
            @Override public void initialize(PluginContext context) throws PluginException {
                throw new PluginException("failing-plugin", "Intentional failure");
            }
        };

        boolean loaded = manager.loadPlugin(failingPlugin);

        assertThat(loaded).isFalse();
        assertThat(manager.getPluginState("failing-plugin")).isEqualTo(Plugin.PluginState.FAILED);
    }

    @Test
    @DisplayName("Should shutdown all plugins")
    void shouldShutdownAllPlugins() {
        manager.loadPlugin(createTestPlugin("plugin-1", "Plugin 1"));
        manager.loadPlugin(createTestPlugin("plugin-2", "Plugin 2"));

        manager.shutdown();

        assertThat(manager.getPlugins()).isEmpty();
    }

    @Test
    @DisplayName("Should discover and load from empty directory")
    void shouldDiscoverAndLoadFromEmptyDirectory() {
        var loaded = manager.discoverAndLoad();

        // Should not throw, may load service-provided plugins
        assertThat(loaded).isNotNull();
    }

    @Test
    @DisplayName("Should return default state for unknown plugin")
    void shouldReturnDefaultStateForUnknownPlugin() {
        Plugin.PluginState state = manager.getPluginState("unknown");

        assertThat(state).isEqualTo(Plugin.PluginState.LOADED);
    }

    private Plugin createTestPlugin(String id, String name) {
        return new Plugin() {
            private PluginState state = PluginState.LOADED;

            @Override public String getId() { return id; }
            @Override public String getName() { return name; }
            @Override public String getVersion() { return "1.0.0"; }
            @Override public String getDescription() { return "Test plugin"; }

            @Override
            public void initialize(PluginContext context) {
                state = PluginState.ACTIVE;
            }

            @Override
            public void shutdown() {
                state = PluginState.STOPPED;
            }

            @Override
            public PluginState getState() {
                return state;
            }
        };
    }
}
