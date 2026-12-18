package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.TextComponents;
import dev.bvengo.modcore.client.render.ItemIconRenderer;
import dev.bvengo.modcore.client.compat.WidgetGeometry;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Shared item presentation, tooltip and narration. Consumers define the press action. */
public abstract class ItemIconButton extends AbstractButton {
    private static final int HOVER_COLOUR = 0x80FFFFFF;

    private final Minecraft minecraft;
    private final ItemStack itemStack;

    protected ItemIconButton(Minecraft minecraft, ItemStack itemStack, int size) {
        super(0, 0, size, size, TextComponents.empty());
        this.minecraft = Objects.requireNonNull(minecraft, "minecraft");
        this.itemStack = Objects.requireNonNull(itemStack, "itemStack");
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    //? if >=26.4 {
    public void extractContents(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
    //?} else if >=1.20 {
    /*public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
    *///?} else {
    /*public void extractContents(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
        dev.bvengo.modcore.client.render.LegacyGuiGraphics graphics = new dev.bvengo.modcore.client.render.LegacyGuiGraphics(pose);
    *///?}
        if (WidgetGeometry.hovered(this) || isFocused()) {
            graphics.fill(WidgetGeometry.x(this), WidgetGeometry.y(this), WidgetGeometry.right(this), WidgetGeometry.bottom(this), HOVER_COLOUR);
        }

        ItemIconRenderer.draw(graphics, itemStack, WidgetGeometry.x(this), WidgetGeometry.y(this), Math.min(width, height),
                width / 2.0f - 8, height / 2.0f - 8);
        if (WidgetGeometry.hovered(this)) {
            //? if >=1.21.6 {
            graphics.setTooltipForNextFrame(minecraft.font, itemStack, mouseX, mouseY);
            //?} else {
            /*graphics.renderTooltip(minecraft.font, itemStack, mouseX, mouseY);
            *///?}
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, TextComponents.translatable("narration.item", itemStack.getHoverName()));
    }
}
