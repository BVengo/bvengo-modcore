package dev.bvengo.modcore.client.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
//? if <1.19 {
/*import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
*///?}

/** Component factories without requiring the newer static Minecraft API. */
public final class TextComponents {
    private TextComponents() {
    }

    /** Creates a translated component with optional format arguments. */
    public static MutableComponent translatable(String key, Object... arguments) {
        //? if >=1.19 {
        return Component.translatable(key, arguments);
        //?} else {
        /*return new TranslatableComponent(key, arguments);
        *///?}
    }

    /** Creates unformatted literal text. */
    public static MutableComponent literal(String text) {
        //? if >=1.19 {
        return Component.literal(text);
        //?} else {
        /*return new TextComponent(text);
        *///?}
    }

    /** Creates an empty mutable component. */
    public static MutableComponent empty() {
        return literal("");
    }
}
