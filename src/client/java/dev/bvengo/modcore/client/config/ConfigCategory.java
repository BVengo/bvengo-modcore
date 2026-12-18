package dev.bvengo.modcore.client.config;

import java.util.List;

/** A translated category of configuration groups. */
public record ConfigCategory(String key, List<ConfigGroup> groups) {
    public ConfigCategory {
        groups = List.copyOf(groups);
    }
}
