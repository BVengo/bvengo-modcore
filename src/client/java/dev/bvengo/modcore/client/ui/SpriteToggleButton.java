package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.TextComponents;
import java.util.Objects;
import java.util.function.Consumer;
//? if >=1.21.9 {
import net.minecraft.client.input.InputWithModifiers;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class SpriteToggleButton extends SpriteButton {
    private final Consumer<Boolean> onChange;

    public SpriteToggleButton(int x, int y, int width, int height, Component label,
            ButtonSprites sprites, boolean selected, Consumer<Boolean> onChange) {
        super(x, y, width, height, label, sprites, button -> {});

        setSelected(selected);
        this.onChange = Objects.requireNonNull(onChange, "onChange");
    }

    @Override
    //? if >=1.21.9 {
    public void onPress(InputWithModifiers input) {
    //?} else {
    /*public void onPress() {
    *///?}
        setSelected(!isSelected());
        onChange.accept(isSelected());
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return TextComponents.translatable("bvengomodcore.button.toggle", getMessage(),
                TextComponents.translatable(isSelected() ? "options.on" : "options.off"));
    }
}
