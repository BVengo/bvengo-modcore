package dev.bvengo.modcore.client.config;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.KeyEvent;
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

        slider.keyPressed(key(InputConstants.KEY_SPACE));
        slider.keyPressed(key(InputConstants.KEY_RIGHT));
        assertEquals(6, setting.get());

        slider.keyPressed(key(InputConstants.KEY_LEFT));
        assertEquals(5, setting.get());

        for (int index = 0; index < 20; index++) {
            slider.keyPressed(key(InputConstants.KEY_LEFT));
        }
        assertEquals(1, setting.get());

        for (int index = 0; index < 20; index++) {
            slider.keyPressed(key(InputConstants.KEY_RIGHT));
        }
        assertEquals(16, setting.get());
    }

    private static KeyEvent key(int code) {
        //? if >=26.4 {
        return new KeyEvent(code, 0, 0, false);
        //?} else {
        /*return new KeyEvent(code, 0, 0);
        *///?}
    }

    @Test
    void liveToggleResetAndUndoKeepOpeningValueSeparateFromDefault() {
        AtomicBoolean setting = new AtomicBoolean(true);
        ConfigOption<Boolean> option = ConfigOption.toggle("enabled", setting::get, setting::set, false);
        Button widget = (Button) option.createWidget(0, 0, 100);

        widget.onPress(null);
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
