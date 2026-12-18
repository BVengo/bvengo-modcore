package dev.bvengo.modcore.client.render;

//? if <1.20 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;
*///?}

/** GUI drawing bridge for the pose-based rendering APIs before Minecraft 1.20. */
public final class LegacyGuiGraphics {
    //? if >=1.20 {
    private LegacyGuiGraphics() {
    }
    //?} else {
    /*private final PoseStack pose;
    private final Deque<Scissor> scissors = new ArrayDeque<>();
    *///?}

    /** Wraps the caller's pose without taking ownership of its state. */
    //? if <1.20 {
    /*public LegacyGuiGraphics(PoseStack pose) {
        this.pose = pose;
    }
    *///?}

    /** Returns the pose supplied by the native screen or widget callback. */
    //? if <1.20 {
    /*public PoseStack pose() {
        return pose;
    }
    *///?}

    /** Draws an undecorated item while preserving Minecraft's global model-view pose. */
    //? if <1.20 {
    /*public void fakeItem(ItemStack stack, int x, int y) {
        //? if >=1.19.4 {
        Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(pose, stack, x, y);
        //?} else {
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        try {
            modelView.mulPoseMatrix(pose.last().pose());
            RenderSystem.applyModelViewMatrix();
            Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(stack, x, y);
        } finally {
            modelView.popPose();
            RenderSystem.applyModelViewMatrix();
        }
        //?}
    }
    *///?}

    /** Draws a GUI rectangle above item model depth, preserving the caller's depth state. */
    //? if <1.20 {
    /*public void fill(int left, int top, int right, int bottom, int colour) {
        boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        RenderSystem.disableDepthTest();
        try {
            GuiComponent.fill(pose, left, top, right, bottom, colour);
        } finally {
            if (depthTest) {
                RenderSystem.enableDepthTest();
            }
        }
    }
    *///?}

    /** Draws a complete sprite texture at its requested GUI dimensions. */
    //? if <1.20 {
    /*public void blit(Identifier texture, int x, int y, float u, float v, int width, int height,
            int textureWidth, int textureHeight) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
        GuiComponent.blit(pose, x, y, u, v, width, height, textureWidth, textureHeight);
    }
    *///?}

    /** Draws translated text with an optional shadow. */
    //? if <1.20 {
    /*public void text(Font font, Component text, int x, int y, int colour, boolean shadow) {
        if (shadow) {
            font.drawShadow(pose, text, x, y, colour);
        } else {
            font.draw(pose, text, x, y, colour);
        }
    }
    *///?}

    /** Draws a centred, shaped label using the vanilla text renderer. */
    //? if <1.20 {
    /*public void centeredText(Font font, FormattedCharSequence text, int x, int y, int colour) {
        font.drawShadow(pose, text, x - font.width(text) / 2.0f, y, colour);
    }
    *///?}

    /** Draws an item tooltip through the active native screen. */
    //? if <1.20 {
    /*public void renderTooltip(Font font, ItemStack stack, int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null) {
            minecraft.screen.renderTooltip(pose, minecraft.screen.getTooltipFromItem(stack),
                    stack.getTooltipImage(), mouseX, mouseY);
        }
    }
    *///?}

    /** Clips to a GUI rectangle while retaining an existing parent scissor. */
    //? if <1.20 {
    /*public void enableScissor(int left, int top, int right, int bottom) {
        boolean enabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        int[] previous = new int[4];
        GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, previous);
        scissors.push(new Scissor(enabled, previous));

        Minecraft minecraft = Minecraft.getInstance();
        double scale = minecraft.getWindow().getGuiScale();
        int x = (int) Math.floor(left * scale);
        int y = minecraft.getWindow().getHeight() - (int) Math.ceil(bottom * scale);
        int width = Math.max(0, (int) Math.ceil((right - left) * scale));
        int height = Math.max(0, (int) Math.ceil((bottom - top) * scale));
        if (enabled) {
            int endX = Math.min(x + width, previous[0] + previous[2]);
            int endY = Math.min(y + height, previous[1] + previous[3]);
            x = Math.max(x, previous[0]);
            y = Math.max(y, previous[1]);
            width = Math.max(0, endX - x);
            height = Math.max(0, endY - y);
        }
        RenderSystem.enableScissor(x, y, width, height);
    }
    *///?}

    /** Restores the parent scissor saved by the matching enable call. */
    //? if <1.20 {
    /*public void disableScissor() {
        Scissor previous = scissors.pop();
        if (previous.enabled()) {
            int[] bounds = previous.bounds();
            RenderSystem.enableScissor(bounds[0], bounds[1], bounds[2], bounds[3]);
        } else {
            RenderSystem.disableScissor();
        }
    }

    private record Scissor(boolean enabled, int[] bounds) {
    }
    *///?}
}
