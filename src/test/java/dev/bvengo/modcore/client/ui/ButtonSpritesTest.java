package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.ResourceIds;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ButtonSpritesTest {
    @Test
    void preservesConsumerNamespaceAndSpriteNamingConvention() {
        ButtonSprites sprites = ButtonSprites.forButton(ResourceIds.of("consumer", "filter"));

        assertEquals("consumer:filter_button_off", sprites.off().toString());
        assertEquals("consumer:filter_button_on", sprites.on().toString());
        assertEquals("consumer:filter_button_off_hovered", sprites.offFocused().toString());
        assertEquals("consumer:filter_button_on_hovered", sprites.onFocused().toString());
    }

    @Test
    void resolvesEverySelectionAndFocusCombination() {
        ButtonSprites sprites = ButtonSprites.forButton(ResourceIds.of("consumer", "filter"));

        assertEquals(sprites.off(), sprites.select(false, false));
        assertEquals(sprites.on(), sprites.select(true, false));
        assertEquals(sprites.offFocused(), sprites.select(false, true));
        assertEquals(sprites.onFocused(), sprites.select(true, true));
    }
}
