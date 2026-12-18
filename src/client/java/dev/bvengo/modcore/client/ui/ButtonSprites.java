package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.ResourceIds;
import java.util.Objects;
import net.minecraft.resources.Identifier;

public record ButtonSprites(Identifier off, Identifier on, Identifier offFocused, Identifier onFocused) {
    public ButtonSprites {
        Objects.requireNonNull(off, "off");
        Objects.requireNonNull(on, "on");
        Objects.requireNonNull(offFocused, "offFocused");
        Objects.requireNonNull(onFocused, "onFocused");
    }

    public static ButtonSprites forButton(Identifier button) {
        String path = button.getPath() + "_button_";
        String namespace = button.getNamespace();

        return new ButtonSprites(
                ResourceIds.of(namespace, path + "off"),
                ResourceIds.of(namespace, path + "on"),
                ResourceIds.of(namespace, path + "off_hovered"),
                ResourceIds.of(namespace, path + "on_hovered"));
    }

    public Identifier select(boolean selected, boolean focused) {
        if (selected) {
            return focused ? onFocused : on;
        }

        return focused ? offFocused : off;
    }
}
