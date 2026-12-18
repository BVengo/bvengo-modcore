package dev.bvengo.modcore.config;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonConfigMigrationTest {
    @TempDir
    Path directory;

    @Test
    void backsUpExactBytesAndDoesNotRewriteAnAlreadyMigratedFile() throws IOException {
        Path file = directory.resolve("config.json");
        Path backup = directory.resolve("config.json.bak");
        String original = "{\r\n  \"enabled\": false\r\n}";
        Files.writeString(file, original);

        JsonConfigMigration.migrate(file, backup, new Gson(), json -> {
            json.addProperty("schemaVersion", 1);
            return json;
        });
        assertEquals(original, Files.readString(backup));

        String migrated = Files.readString(file);
        JsonConfigMigration.migrate(file, backup, new Gson(), json -> json);
        assertEquals(migrated, Files.readString(file));
        assertEquals(original, Files.readString(backup));
    }

    @Test
    void validationFailureLeavesOriginalUntouchedWithoutCreatingBackup() throws IOException {
        Path file = directory.resolve("config.json");
        Path backup = directory.resolve("config.json.bak");
        Files.writeString(file, "{\"enabled\":false}");

        assertThrows(JsonParseException.class, () -> JsonConfigMigration.migrate(file, backup, new Gson(), json -> {
            throw new JsonParseException("Invalid setting");
        }));
        assertEquals("{\"enabled\":false}", Files.readString(file));
        assertFalse(Files.exists(backup));
    }

    @Test
    void existingBackupBlocksReplacementAndRetainsBothFiles() throws IOException {
        Path file = directory.resolve("config.json");
        Path backup = directory.resolve("config.json.bak");
        Files.writeString(file, "{}");
        Files.writeString(backup, "older recovery data");

        assertThrows(FileAlreadyExistsException.class, () -> JsonConfigMigration.migrate(file, backup, new Gson(), json -> {
            json.addProperty("schemaVersion", 1);
            return json;
        }));
        assertEquals("{}", Files.readString(file));
        assertEquals("older recovery data", Files.readString(backup));
    }
}
