package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.WidgetGeometry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;

/** Centres a label horizontally and vertically in its bounds. */
public final class CenteredTextWidget extends AbstractWidget {
    private final Font font;

    public CenteredTextWidget(int x, int y, int width, int height, Component message, Font font) {
        super(x, y, width, height, message);
        this.font = font;
        this.active = false;
    }

    @Override
    //? if >=26.4 {
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
    //?} else if >=1.20 {
    /*public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
    *///?} else {
    /*public void extractWidgetRenderState(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
        dev.bvengo.modcore.client.render.LegacyGuiGraphics graphics = new dev.bvengo.modcore.client.render.LegacyGuiGraphics(pose);
    *///?}
        int centreX = WidgetGeometry.x(this) + getWidth() / 2;
        int textY = WidgetGeometry.y(this) + (getHeight() - font.lineHeight) / 2;

        graphics.centeredText(font, getMessage().getVisualOrderText(), centreX, textY, 0xFFFFFFFF);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
    }
}
