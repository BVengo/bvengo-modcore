package dev.bvengo.modcore.client.config;

import java.util.List;

/** Consumer-owned group title, initial collapsed state and live option bindings. */
public record ConfigGroup(String key, boolean initiallyCollapsed, List<ConfigOption<?>> options) {
    public ConfigGroup {
        options = List.copyOf(options);
    }
}
