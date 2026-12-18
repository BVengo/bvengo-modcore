package dev.bvengo.modcore.client.compat;

import java.util.Objects;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Native button construction shared by old and current config screens. */
public final class GuiButtons {
    private GuiButtons() {
    }

    /** Starts a native button with Minecraft's standard dimensions. */
    public static Builder builder(Component message, Button.OnPress action) {
        return new Builder(message, action);
    }

    /** Retains layout values until the target's native button can be constructed. */
    public static final class Builder {
        private final Component message;
        private final Button.OnPress action;
        private int x;
        private int y;
        private int width = 150;
        private int height = 20;

        private Builder(Component message, Button.OnPress action) {
            this.message = Objects.requireNonNull(message);
            this.action = Objects.requireNonNull(action);
        }

        /** Sets button bounds in GUI pixels. */
        public Builder bounds(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            return this;
        }

        /** Sets the width while retaining the standard height. */
        public Builder width(int width) {
            this.width = width;
            return this;
        }

        /** Creates a button using the native API for this Minecraft target. */
        public Button build() {
            //? if >=1.19.3 {
            return Button.builder(message, action).bounds(x, y, width, height).build();
            //?} else {
            /*return new Button(x, y, width, height, message, action);
            *///?}
        }
    }
}
