package dev.bvengo.modcore.client.ui;

//? if >=1.21.9 {
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;

/** Activates on mouse release inside the button, or immediately for keyboard activation. */
public class SpriteTriggerButton extends SpriteButton {
    public SpriteTriggerButton(int x, int y, int width, int height, Component label,
            ButtonSprites sprites, OnPress onPress) {
        super(x, y, width, height, label, sprites, onPress);
    }

    //? if >=1.21.9 {
    @Override
    public void onPress(InputWithModifiers input) {
        if (input instanceof MouseButtonEvent) {
            setSelected(true);
        } else {
            onPress.onPress(this);
        }
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        release(event.x(), event.y());
    }
    //?} else {
    /*@Override
    public void onPress() {
        onPress.onPress(this);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        setSelected(true);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        release(mouseX, mouseY);
    }
    *///?}

    private void release(double mouseX, double mouseY) {
        boolean activate = isSelected() && active && isMouseOver(mouseX, mouseY);
        setSelected(false);

        if (activate) {
            onPress.onPress(this);
        }
    }
}
