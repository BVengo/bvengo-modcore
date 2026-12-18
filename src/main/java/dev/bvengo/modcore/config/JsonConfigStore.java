package dev.bvengo.modcore.config;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Explicit JSON persistence with caller-owned validation and migration.
 * Instances do not cache values. Callers must serialise concurrent access.
 */
public final class JsonConfigStore<T> {
    private final Path file;
    private final Gson gson;
    private final TypeToken<T> type;

    /** Uses the supplied Gson instance, including any consumer-specific adapters. */
    public JsonConfigStore(Path file, Gson gson, TypeToken<T> type) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        this.gson = Objects.requireNonNull(gson, "gson");
        this.type = Objects.requireNonNull(type, "type");
    }

    /**
     * Reads UTF-8 JSON, returning fresh defaults only when the file is absent.
     * Does not create, repair or rewrite files.
     *
     * @throws IOException if reading fails
     * @throws JsonParseException if JSON is malformed, empty or null
     */
    public T load(Supplier<? extends T> defaults) throws IOException {
        Objects.requireNonNull(defaults, "defaults");

        Reader reader;
        try {
            reader = Files.newBufferedReader(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException exception) {
            return Objects.requireNonNull(defaults.get(), "defaults returned null");
        }

        try (reader) {
            T value = gson.fromJson(reader, type.getType());
            if (value == null) {
                throw new JsonParseException("Config must contain a non-null JSON value: " + file);
            }

            return value;
        } catch (JsonParseException exception) {
            if (exception.getCause() instanceof IOException ioException) {
                throw ioException;
            }

            throw exception;
        }
    }

    /**
     * Writes to a sibling temporary file before replacing the destination.
     * Uses an atomic move where supported, otherwise a normal replacement.
     * A serialisation failure leaves the existing destination untouched.
     *
     * @throws IOException if writing or replacing the file fails
     */
    public void save(T value) throws IOException {
        Objects.requireNonNull(value, "value");

        Path directory = file.getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, ".modcore-", ".json.tmp");

        try {
            write(temporary, value);
            replace(temporary);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void write(Path temporary, T value) throws IOException {
        try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
            gson.toJson(value, type.getType(), writer);
            writer.write('\n');
        }
    }

    private void replace(Path temporary) throws IOException {
        try {
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
