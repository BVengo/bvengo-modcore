package dev.bvengo.modcore.client.config;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigScreenRegistryTest {
    @Test
    void duplicateIdDoesNotReplaceOriginalRegistration() {
        Identifier id = Identifier.fromNamespaceAndPath("test", "duplicate");
        ConfigScreenRegistry.register(id, Component.literal("Original"), parent -> parent);

        assertThrows(IllegalArgumentException.class,
                () -> ConfigScreenRegistry.register(id, Component.literal("Replacement"), parent -> parent));
        ConfigScreenRegistry.Entry entry = ConfigScreenRegistry.entries().stream()
                .filter(candidate -> candidate.id().equals(id)).findFirst().orElseThrow();
        assertEquals("Original", entry.title().getString());
    }

    @Test
    void snapshotsRemainUnchangedByLaterRegistrations() {
        List<ConfigScreenRegistry.Entry> snapshot = ConfigScreenRegistry.entries();
        Identifier id = Identifier.fromNamespaceAndPath("test", "snapshot");

        ConfigScreenRegistry.register(id, Component.literal("Later"), parent -> parent);

        assertTrue(snapshot.stream().noneMatch(entry -> entry.id().equals(id)));
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }

    @Test
    void registeredTitleIsDefensivelyCopied() {
        MutableComponent title = Component.literal("Original");
        ConfigScreenRegistry.Entry entry = new ConfigScreenRegistry.Entry(
                Identifier.fromNamespaceAndPath("test", "title"), title, parent -> parent);

        title.append(" changed");
        ((MutableComponent) entry.title()).append(" also changed");

        assertEquals("Original", entry.title().getString());
    }

    @Test
    void nullFactoryResultFailsAtCreationBoundary() {
        ConfigScreenRegistry.Entry entry = new ConfigScreenRegistry.Entry(
                Identifier.fromNamespaceAndPath("test", "null"), Component.literal("Null"), parent -> null);

        assertThrows(NullPointerException.class, () -> entry.create(null));
    }
}
