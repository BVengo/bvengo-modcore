package dev.bvengo.modcore.client.config;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractWidget;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
//?}
import com.mojang.blaze3d.platform.InputConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigOptionTest {
    @Test
    void keyboardSliderMovesOneIntegerPerPressAndClampsAtBothEnds() {
        AtomicInteger setting = new AtomicInteger(5);
        ConfigOption<Integer> option = ConfigOption.integer("size", setting::get, setting::set, 10, 1, 16, () -> true);
        AbstractWidget slider = option.createWidget(0, 0, 300);

        press(slider, InputConstants.KEY_SPACE);
        press(slider, InputConstants.KEY_RIGHT);
        assertEquals(6, setting.get());

        press(slider, InputConstants.KEY_LEFT);
        assertEquals(5, setting.get());

        for (int index = 0; index < 20; index++) {
            press(slider, InputConstants.KEY_LEFT);
        }
        assertEquals(1, setting.get());

        for (int index = 0; index < 20; index++) {
            press(slider, InputConstants.KEY_RIGHT);
        }
        assertEquals(16, setting.get());
    }

    private static void press(AbstractWidget widget, int code) {
        //? if >=26.4 {
        widget.keyPressed(new KeyEvent(code, 0, 0, false));
        //?} else if >=1.21.9 {
        /*widget.keyPressed(new KeyEvent(code, 0, 0));
        *///?} else {
        /*widget.keyPressed(code, 0, 0);
        *///?}
    }

    private static void activate(Button button) {
        //? if >=1.21.9 {
        button.onPress(null);
        //?} else {
        /*button.onPress();
        *///?}
    }

    @Test
    void liveToggleResetAndUndoKeepOpeningValueSeparateFromDefault() {
        AtomicBoolean setting = new AtomicBoolean(true);
        ConfigOption<Boolean> option = ConfigOption.toggle("enabled", setting::get, setting::set, false);
        Button widget = (Button) option.createWidget(0, 0, 100);

        activate(widget);
        assertFalse(setting.get());
        assertFalse(option.isModified());

        option.undo();
        assertTrue(setting.get());
        assertTrue(option.isModified());

        option.reset();
        assertFalse(setting.get());
    }

    @Test
    void conditionalAvailabilityTracksTheControllingSetting() {
        AtomicBoolean enabled = new AtomicBoolean(false);
        AtomicInteger setting = new AtomicInteger(4);
        ConfigOption<Integer> option = ConfigOption.integer("size", setting::get, setting::set, 10, 1, 16, enabled::get);

        assertFalse(option.isAvailable());
        enabled.set(true);
        assertTrue(option.isAvailable());

        option.reset();
        assertEquals(10, setting.get());
        option.undo();
        assertEquals(4, setting.get());
    }
}
