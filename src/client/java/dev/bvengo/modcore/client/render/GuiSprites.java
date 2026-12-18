package dev.bvengo.modcore.client.render;

import dev.bvengo.modcore.client.compat.ResourceIds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}

/** GUI sprite drawing through the native atlas or the earlier texture API. */
public final class GuiSprites {
    private GuiSprites() {
    }

    /** Draws a GUI sprite, skipping empty rectangles. */
    public static void draw(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }

        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
        //?} else if >=1.21.6 {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
        *///?} else if >=1.21.2 {
        /*graphics.blitSprite(RenderType::guiTextured, sprite, x, y, width, height);
        *///?} else if >=1.20.2 {
        /*graphics.blitSprite(sprite, x, y, width, height);
        *///?} else {
        /*if (sprite.getNamespace().equals("minecraft")) {
            String path = sprite.getPath();
            if (path.equals("container/slot")) {
                frame(graphics, x, y, width, height, 0xFF373737, 0xFFFFFFFF, 0xFF8B8B8B);
                return;
            }
            if (path.equals("widget/scroller")) {
                frame(graphics, x, y, width, height, 0xFFC0C0C0, 0xFF555555, 0xFF808080);
                return;
            }
            if (path.equals("widget/scroller_background")) {
                graphics.fill(x, y, x + width, y + height, 0xFF101010);
                return;
            }
        }

        Identifier texture = ResourceIds.of(sprite.getNamespace(), "textures/gui/sprites/" + sprite.getPath() + ".png");
        graphics.blit(texture, x, y, 0.0f, 0.0f, width, height, width, height);
        *///?}
    }

    //? if <1.20.2 {
    /*private static void frame(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
            int topLeft, int bottomRight, int inside) {
        graphics.fill(x, y, x + width, y + height, topLeft);
        graphics.fill(x + 1, y + 1, x + width, y + height, bottomRight);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, inside);
    }
    *///?}
}
