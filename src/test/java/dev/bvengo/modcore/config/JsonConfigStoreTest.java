package dev.bvengo.modcore.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonConfigStoreTest {
    @TempDir
    Path directory;

    @Test
    void missingFileUsesDefaultsWithoutWriting() throws IOException {
        Path file = directory.resolve("missing/config.json");
        JsonConfigStore<Settings> store = settingsStore(file, new Gson());

        Settings settings = store.load(() -> new Settings("default", true));

        assertEquals(new Settings("default", true), settings);
        assertFalse(Files.exists(file.getParent()));
    }

    @Test
    void savesAndReplacesUtf8ConfigInNestedDirectory() throws IOException {
        Path file = directory.resolve("nested/config.json");
        JsonConfigStore<Settings> store = settingsStore(file, new GsonBuilder().setPrettyPrinting().create());
        Settings settings = new Settings("\u00e9\u65e5", false);

        store.save(new Settings("original", true));
        store.save(settings);

        assertEquals(settings, store.load(() -> new Settings("unused", true)));
        assertEquals(1, childCount(file.getParent()));
    }

    @Test
    void malformedConfigIsPreservedAndDoesNotUseDefaults() throws IOException {
        Path file = directory.resolve("broken.json");
        String original = "{\"enabled\": [";
        Files.writeString(file, original);
        JsonConfigStore<Settings> store = settingsStore(file, new Gson());

        assertThrows(JsonParseException.class, () -> store.load(() -> {
            throw new AssertionError("Defaults must not hide malformed JSON");
        }));
        assertEquals(original, Files.readString(file));
    }

    @Test
    void nullAndEmptyJsonAreRejectedWithoutRewriting() throws IOException {
        Path file = directory.resolve("empty.json");
        JsonConfigStore<Settings> store = settingsStore(file, new Gson());

        for (String contents : List.of("null", "", "  ")) {
            Files.writeString(file, contents);

            assertThrows(JsonParseException.class, () -> store.load(() -> new Settings("unused", true)));
            assertEquals(contents, Files.readString(file));
        }
    }

    @Test
    void failedSerialisationPreservesDestinationAndCleansTemporaryFile() throws IOException {
        Path file = directory.resolve("config.json");
        String original = "{\"name\":\"keep\",\"enabled\":true}";
        Files.writeString(file, original);

        JsonSerializer<Settings> failingSerializer = (value, type, context) -> {
            throw new IllegalStateException("Cannot serialise settings");
        };
        Gson gson = new GsonBuilder().registerTypeAdapter(Settings.class, failingSerializer).create();
        JsonConfigStore<Settings> store = settingsStore(file, gson);

        assertThrows(IllegalStateException.class, () -> store.save(new Settings("replacement", false)));
        assertEquals(original, Files.readString(file));
        assertEquals(1, childCount(directory));
    }

    @Test
    void typeTokenPreservesNestedGenericTypes() throws IOException {
        TypeToken<Map<String, List<Settings>>> type = new TypeToken<>() {};
        JsonConfigStore<Map<String, List<Settings>>> store =
                new JsonConfigStore<>(directory.resolve("generic.json"), new Gson(), type);
        Map<String, List<Settings>> settings = Map.of("profiles", List.of(new Settings("first", true)));

        store.save(settings);

        assertEquals(settings, store.load(Map::of));
    }

    @Test
    void readFailureIsNotReplacedWithDefaults() throws IOException {
        Path file = Files.createDirectory(directory.resolve("directory.json"));
        JsonConfigStore<Settings> store = settingsStore(file, new Gson());

        assertThrows(IOException.class, () -> store.load(() -> {
            throw new AssertionError("Defaults must not hide read failures");
        }));
    }

    @Test
    void nullValuesAndNullDefaultsAreRejected() {
        JsonConfigStore<Settings> store = settingsStore(directory.resolve("config.json"), new Gson());

        assertThrows(NullPointerException.class, () -> store.save(null));
        assertThrows(NullPointerException.class, () -> store.load(() -> null));
    }

    private JsonConfigStore<Settings> settingsStore(Path file, Gson gson) {
        return new JsonConfigStore<>(file, gson, TypeToken.get(Settings.class));
    }

    private long childCount(Path directory) throws IOException {
        try (Stream<Path> children = Files.list(directory)) {
            return children.count();
        }
    }

    private static final class Settings {
        private final String name;
        private final boolean enabled;

        private Settings(String name, boolean enabled) {
            this.name = name;
            this.enabled = enabled;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Settings settings)) {
                return false;
            }

            return name.equals(settings.name) && enabled == settings.enabled;
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(name, enabled);
        }
    }
}
