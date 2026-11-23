package dev.bvengo.modcore.client.ui;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class SpriteToggleButton extends Button {
    private final ButtonSprites sprites;
    private final Consumer<Boolean> onChange;
    private boolean selected;

    public SpriteToggleButton(int x, int y, int width, int height, Component label,
            ButtonSprites sprites, boolean selected, Consumer<Boolean> onChange) {
        super(x, y, width, height, Objects.requireNonNull(label, "label"), button -> {}, DEFAULT_NARRATION);

        this.sprites = Objects.requireNonNull(sprites, "sprites");
        this.selected = selected;
        this.onChange = Objects.requireNonNull(onChange, "onChange");
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        selected = !selected;
        onChange.accept(selected);
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return Component.translatable("bvengomodcore.button.toggle", getMessage(),
                Component.translatable(selected ? "options.on" : "options.off"));
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprites.select(selected, isHoveredOrFocused()),
                getX(), getY(), width, height);
    }
}
