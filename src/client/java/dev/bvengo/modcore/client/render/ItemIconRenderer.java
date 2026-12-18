package dev.bvengo.modcore.client.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.6 {
import org.joml.Matrix3x2fStack;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

/** Shared item-atlas drawing without consumer-specific rendering mixins. */
public final class ItemIconRenderer {
    private ItemIconRenderer() {
    }

    /** Draws a normal inventory-sized item without count or durability decorations. */
    public static void draw(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        graphics.fakeItem(stack, x, y);
    }

    /** Draws an item at a pixel size and offset, restoring the caller's pose on failure. */
    public static void draw(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y,
            float size, float offsetX, float offsetY) {
        if (size == 0) {
            return;
        }

        ItemIconPlacement placement = ItemIconPlacement.at(x, y, size, offsetX, offsetY);
        withScale(graphics.pose(), placement.scale(),
                () -> {
                    //? if <1.20 {
                    /*// Pose-based item models need an explicit layer above the containing item.
                    graphics.pose().translate(0.0, 0.0, 200.0);
                    *///?}
                    graphics.fakeItem(stack, placement.x(), placement.y());
                });
    }

    //? if >=1.21.6 {
    static void withScale(Matrix3x2fStack pose, float scale, Runnable draw) {
        pose.pushMatrix();
        try {
            pose.scale(scale, scale);
            draw.run();
        } finally {
            pose.popMatrix();
        }
    }
    //?} else {
    /*static void withScale(PoseStack pose, float scale, Runnable draw) {
        pose.pushPose();
        try {
            pose.scale(scale, scale, 1.0f);
            draw.run();
        } finally {
            pose.popPose();
        }
    }
    *///?}
}
