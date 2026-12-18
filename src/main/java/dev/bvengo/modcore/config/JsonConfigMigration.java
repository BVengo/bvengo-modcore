package dev.bvengo.modcore.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.UnaryOperator;

/** Applies a validated JSON transformation with an exclusive, byte-preserving backup. */
public final class JsonConfigMigration {
    private JsonConfigMigration() {
    }

    /**
     * Returns migrated JSON, writing only when the transformation changes an existing file.
     * The transformation must validate before returning. An existing backup blocks migration
     * rather than overwriting recovery data. Callers must serialise file access.
     */
    public static JsonObject migrate(Path file, Path backup, Gson gson, UnaryOperator<JsonObject> migration)
            throws IOException {
        JsonConfigStore<JsonObject> store = new JsonConfigStore<>(file, gson, TypeToken.get(JsonObject.class));
        JsonObject original = store.load(JsonObject::new);
        JsonObject migrated = migration.apply(original.deepCopy());

        if (!original.equals(migrated) && Files.exists(file)) {
            Files.copy(file, backup);
            store.save(migrated);
        }

        return migrated;
    }
}
