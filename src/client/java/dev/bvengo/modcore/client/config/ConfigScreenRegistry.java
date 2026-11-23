package dev.bvengo.modcore.client.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ConfigScreenRegistry {
    private static final Map<Identifier, Entry> ENTRIES = new LinkedHashMap<>();

    private ConfigScreenRegistry() {
    }

    public static void register(Identifier id, Component title, Function<Screen, Screen> factory) {
        Entry entry = new Entry(id, title, factory);
        if (ENTRIES.putIfAbsent(id, entry) != null) {
            throw new IllegalArgumentException("Config screen already registered: " + id);
        }
    }

    public static List<Entry> entries() {
        return List.copyOf(ENTRIES.values());
    }

    public record Entry(Identifier id, Component title, Function<Screen, Screen> factory) {
        public Entry {
            Objects.requireNonNull(id, "id");
            title = Objects.requireNonNull(title, "title").copy();
            Objects.requireNonNull(factory, "factory");
        }

        @Override
        public Component title() {
            return title.copy();
        }

        public Screen create(Screen parent) {
            return Objects.requireNonNull(factory.apply(parent), "factory returned null");
        }
    }
}
