package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.render.GuiSprites;
import dev.bvengo.modcore.client.compat.WidgetGeometry;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import dev.bvengo.modcore.client.mixin.WidgetHeightAccessor;

/** A narrated button with consumer-owned selected and focused sprites. */
public class SpriteButton extends Button implements WidgetHeightAccessor {
    private final ButtonSprites sprites;
    private boolean selected;

    public SpriteButton(int x, int y, int width, int height, Component label,
            ButtonSprites sprites, OnPress onPress) {
        //? if >=1.19.3 {
        super(x, y, width, height, Objects.requireNonNull(label, "label"),
                Objects.requireNonNull(onPress, "onPress"), DEFAULT_NARRATION);
        //?} else {
        /*super(x, y, width, height, Objects.requireNonNull(label, "label"),
                Objects.requireNonNull(onPress, "onPress"));
        *///?}

        this.sprites = Objects.requireNonNull(sprites, "sprites");
    }

    @Override
    public void modcore$setHeight(int height) {
        this.height = height;
    }

    /** Returns the right edge on native APIs that predate this convenience method. */
    public int getRight() {
        return getX() + width;
    }

    /** Returns the bottom edge on native APIs that predate this convenience method. */
    public int getBottom() {
        return getY() + height;
    }

    //? if <1.19.4 {
    /*@Override
    public boolean modcore$isHovered() {
        return isHovered;
    }
    *///?}

    //? if <1.19.3 {
    /*public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
    *///?}

    public boolean isSelected() {
        return selected;
    }

    /** Updates the visual state without invoking the action. */
    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    //? if >=26.4 {
    public void extractContents(GuiGraphicsExtractor graphics) {
    //?} else if >=1.20 {
    /*public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
    *///?} else {
    /*public void extractContents(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
        dev.bvengo.modcore.client.render.LegacyGuiGraphics graphics = new dev.bvengo.modcore.client.render.LegacyGuiGraphics(pose);
    *///?}
        boolean highlighted = WidgetGeometry.hovered(this) || isFocused();

        GuiSprites.draw(graphics, sprites.select(selected, highlighted), getX(), getY(), width, height);
    }
}
