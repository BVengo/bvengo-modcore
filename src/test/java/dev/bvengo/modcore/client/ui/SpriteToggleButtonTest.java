package dev.bvengo.modcore.client.ui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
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
        reference[0] = new SpriteToggleButton(0, 0, 20, 20, Component.literal("Enabled"), sprites(), false,
                selected -> {
                    assertEquals(selected, reference[0].isSelected());
                    observed.add(selected);
                });

        reference[0].onPress(null);
        reference[0].onPress(null);

        assertEquals(List.of(true, false), observed);
        assertFalse(reference[0].isSelected());
    }

    @Test
    void programmaticUpdatesDoNotNotifyConsumer() {
        List<Boolean> observed = new ArrayList<>();
        SpriteToggleButton button = new SpriteToggleButton(
                0, 0, 20, 20, Component.literal("Enabled"), sprites(), false, observed::add);

        button.setSelected(true);

        assertTrue(button.isSelected());
        assertTrue(observed.isEmpty());
    }

    @Test
    void narrationIncludesTranslatedState() {
        SpriteToggleButton button = new SpriteToggleButton(
                0, 0, 20, 20, Component.literal("Enabled"), sprites(), false, selected -> {});

        Component off = button.createNarrationMessage();
        button.setSelected(true);
        Component on = button.createNarrationMessage();

        assertEquals("options.off", narratedState(off));
        assertEquals("options.on", narratedState(on));
    }

    private String narratedState(Component narration) {
        TranslatableContents contents = (TranslatableContents) narration.getContents();
        Component state = (Component) contents.getArgs()[1];

        return ((TranslatableContents) state.getContents()).getKey();
    }

    private ButtonSprites sprites() {
        return ButtonSprites.forButton(Identifier.fromNamespaceAndPath("consumer", "filter"));
    }
}
