package dev.bvengo.modcore.client.compat;

import net.minecraft.resources.Identifier;

/** Resource identifier factories across the supported Minecraft mappings. */
public final class ResourceIds {
    private ResourceIds() {
    }

    /** Creates a namespaced identifier. */
    public static Identifier of(String namespace, String path) {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath(namespace, path);
        //?} else {
        /*return new Identifier(namespace, path);
        *///?}
    }

    /** Parses an identifier, using Minecraft's default namespace when omitted. */
    public static Identifier parse(String value) {
        //? if >=1.21 {
        return Identifier.parse(value);
        //?} else {
        /*return new Identifier(value);
        *///?}
    }

    /** Creates an identifier in Minecraft's namespace. */
    public static Identifier minecraft(String path) {
        return of("minecraft", path);
    }
}
