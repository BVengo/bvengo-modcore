package dev.bvengo.modcore.client.ui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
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

        button.onPress(mouse(5, 5));
        assertTrue(button.isSelected());
        assertEquals(0, actions.get());
        button.onRelease(mouse(5, 5));
        button.onRelease(mouse(5, 5));

        assertEquals(1, actions.get());
        assertFalse(button.isSelected());
    }

    @Test
    void releaseOutsideOrAfterDisablingCancelsTheAction() {
        AtomicInteger actions = new AtomicInteger();
        SpriteTriggerButton button = button(actions);

        button.onPress(mouse(5, 5));
        button.onRelease(mouse(30, 30));
        button.onPress(mouse(5, 5));
        button.active = false;
        button.onRelease(mouse(5, 5));

        assertEquals(0, actions.get());
        assertFalse(button.isSelected());
    }

    @Test
    void keyboardActivationDoesNotWaitForAMouseRelease() {
        AtomicInteger actions = new AtomicInteger();
        SpriteTriggerButton button = button(actions);

        //? if >=26.4 {
        button.onPress(new KeyEvent(InputConstants.KEY_SPACE, 0, 0, false));
        //?} else {
        /*button.onPress(new KeyEvent(InputConstants.KEY_SPACE, 0, 0));
        *///?}

        assertEquals(1, actions.get());
        assertFalse(button.isSelected());
    }

    private SpriteTriggerButton button(AtomicInteger actions) {
        return new SpriteTriggerButton(0, 0, 20, 20, Component.literal("Action"),
                ButtonSprites.forButton(Identifier.fromNamespaceAndPath("test", "action")),
                button -> actions.incrementAndGet()) {
            @Override
            public boolean isMouseOver(double mouseX, double mouseY) {
                // Native hit testing reads live client input state on 26.4.
                return isActive() && mouseX >= getX() && mouseX < getRight()
                        && mouseY >= getY() && mouseY < getBottom();
            }
        };
    }

    private MouseButtonEvent mouse(double x, double y) {
        return new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
    }
}
