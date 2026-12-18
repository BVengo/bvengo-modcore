package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.ResourceIds;
import dev.bvengo.modcore.client.compat.TextComponents;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.atomic.AtomicInteger;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpriteTriggerButtonTest {
    @Test
    void mouseReleaseInsideActivatesOnceAndClearsPressedState() {
        AtomicInteger actions = new AtomicInteger();
        SpriteTriggerButton button = button(actions);

        pressMouse(button, 5, 5);
        assertTrue(button.isSelected());
        assertEquals(0, actions.get());
        releaseMouse(button, 5, 5);
        releaseMouse(button, 5, 5);

        assertEquals(1, actions.get());
        assertFalse(button.isSelected());
    }

    @Test
    void releaseOutsideOrAfterDisablingCancelsTheAction() {
        AtomicInteger actions = new AtomicInteger();
        SpriteTriggerButton button = button(actions);

        pressMouse(button, 5, 5);
        releaseMouse(button, 30, 30);
        pressMouse(button, 5, 5);
        button.active = false;
        releaseMouse(button, 5, 5);

        assertEquals(0, actions.get());
        assertFalse(button.isSelected());
    }

    @Test
    void keyboardActivationDoesNotWaitForAMouseRelease() {
        AtomicInteger actions = new AtomicInteger();
        SpriteTriggerButton button = button(actions);

        //? if >=26.4 {
        button.onPress(new KeyEvent(InputConstants.KEY_SPACE, 0, 0, false));
        //?} else if >=1.21.9 {
        /*button.onPress(new KeyEvent(InputConstants.KEY_SPACE, 0, 0));
        *///?} else {
        /*button.onPress();
        *///?}

        assertEquals(1, actions.get());
        assertFalse(button.isSelected());
    }

    private SpriteTriggerButton button(AtomicInteger actions) {
        return new SpriteTriggerButton(0, 0, 20, 20, TextComponents.literal("Action"),
                ButtonSprites.forButton(ResourceIds.of("test", "action")),
                button -> actions.incrementAndGet()) {
            @Override
            public boolean isMouseOver(double mouseX, double mouseY) {
                // Native hit testing reads live client input state on 26.4.
                return isActive() && mouseX >= getX() && mouseX < getRight()
                        && mouseY >= getY() && mouseY < getBottom();
            }
        };
    }

    private static void pressMouse(SpriteTriggerButton button, double x, double y) {
        //? if >=1.21.9 {
        button.onPress(mouse(x, y));
        //?} else {
        /*button.onClick(x, y);
        *///?}
    }

    private static void releaseMouse(SpriteTriggerButton button, double x, double y) {
        //? if >=1.21.9 {
        button.onRelease(mouse(x, y));
        //?} else {
        /*button.onRelease(x, y);
        *///?}
    }

    //? if >=1.21.9 {
    private static MouseButtonEvent mouse(double x, double y) {
        return new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
    }
    //?}
}
