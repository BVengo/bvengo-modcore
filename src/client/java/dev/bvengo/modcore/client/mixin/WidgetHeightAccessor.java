package dev.bvengo.modcore.client.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the height setter missing from older native widget APIs. */
@Mixin(AbstractWidget.class)
public interface WidgetHeightAccessor {
    @Accessor("height")
    void modcore$setHeight(int height);

    //? if <1.19.4 {
    /*@Accessor("isHovered")
    boolean modcore$isHovered();
    *///?}
}
