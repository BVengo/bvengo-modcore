package dev.bvengo.modcore.client.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** GUI sprite drawing compiled against each target's native rendering pipeline. */
public final class GuiSprites {
    private GuiSprites() {
    }

    /** Draws a GUI atlas sprite, skipping empty rectangles. */
    public static void draw(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (width > 0 && height > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
        }
    }
}
