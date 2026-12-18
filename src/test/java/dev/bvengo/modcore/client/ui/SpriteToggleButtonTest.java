package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.ResourceIds;
import dev.bvengo.modcore.client.compat.TextComponents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
//? if >=1.19 {
import net.minecraft.network.chat.contents.TranslatableContents;
//?} else {
/*import net.minecraft.network.chat.TranslatableComponent;
*///?}
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpriteToggleButtonTest {
    @Test
    void userActionsUpdateStateBeforeNotifyingConsumer() {
        List<Boolean> observed = new ArrayList<>();
        SpriteToggleButton[] reference = new SpriteToggleButton[1];
        reference[0] = new SpriteToggleButton(0, 0, 20, 20, TextComponents.literal("Enabled"), sprites(), false,
                selected -> {
                    assertEquals(selected, reference[0].isSelected());
                    observed.add(selected);
                });

        activate(reference[0]);
        activate(reference[0]);

        assertEquals(List.of(true, false), observed);
        assertFalse(reference[0].isSelected());
    }

    @Test
    void programmaticUpdatesDoNotNotifyConsumer() {
        List<Boolean> observed = new ArrayList<>();
        SpriteToggleButton button = new SpriteToggleButton(
                0, 0, 20, 20, TextComponents.literal("Enabled"), sprites(), false, observed::add);

        button.setSelected(true);

        assertTrue(button.isSelected());
        assertTrue(observed.isEmpty());
    }

    @Test
    void narrationIncludesTranslatedState() {
        SpriteToggleButton button = new SpriteToggleButton(
                0, 0, 20, 20, TextComponents.literal("Enabled"), sprites(), false, selected -> {});

        Component off = button.createNarrationMessage();
        button.setSelected(true);
        Component on = button.createNarrationMessage();

        assertEquals("options.off", narratedState(off));
        assertEquals("options.on", narratedState(on));
    }

    private static void activate(SpriteToggleButton button) {
        //? if >=1.21.9 {
        button.onPress(null);
        //?} else {
        /*button.onPress();
        *///?}
    }

    private String narratedState(Component narration) {
        //? if >=1.19 {
        TranslatableContents contents = (TranslatableContents) narration.getContents();
        Component state = (Component) contents.getArgs()[1];

        return ((TranslatableContents) state.getContents()).getKey();
        //?} else {
        /*TranslatableComponent contents = (TranslatableComponent) narration;
        TranslatableComponent state = (TranslatableComponent) contents.getArgs()[1];

        return state.getKey();
        *///?}
    }

    private ButtonSprites sprites() {
        return ButtonSprites.forButton(ResourceIds.of("consumer", "filter"));
    }
}
