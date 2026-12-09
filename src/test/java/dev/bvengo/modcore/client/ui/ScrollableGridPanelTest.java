package dev.bvengo.modcore.client.ui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScrollableGridPanelTest {
    @Test
    void partialLastRowCountsAsAWholeRow() {
        GridMetrics metrics = new GridMetrics(48, 32, 16);

        assertEquals(64, metrics.contentHeight(10));
        assertEquals(32, metrics.maxScroll(10));
        assertEquals(0, metrics.maxScroll(0));
    }

    @Test
    void narrowAndEmptyViewportsDoNotDivideByZero() {
        GridMetrics metrics = new GridMetrics(0, 0, 16);

        assertEquals(1, metrics.columns());
        assertEquals(16, metrics.contentHeight(1));
        assertEquals(0, metrics.centringOffset());
    }

    @Test
    void scrolledChildrenCannotBeClickedThroughTheHeader() {
        ScrollableGridPanel<SpriteButton> panel = panel();
        List<SpriteButton> items = buttons(10);
        panel.setItems(items, true);
        panel.setScrollAmount(32);

        assertTrue(panel.getChildAt(5, 1).isEmpty());
        assertSame(items.get(6), panel.getChildAt(5, 17).orElseThrow());
        assertTrue(panel.getChildAt(5, 49).isEmpty());
    }

    @Test
    void filteringClampsRetainedScrollAndClearsRemovedFocus() {
        ScrollableGridPanel<SpriteButton> panel = panel();
        List<SpriteButton> items = buttons(10);
        panel.setItems(items, true);
        panel.setFocused(items.get(9));
        assertEquals(32, panel.scrollAmount());

        panel.setItems(items.subList(0, 1), false);

        assertEquals(0, panel.scrollAmount());
        assertNull(panel.getFocused());
        assertSame(items.getFirst(), panel.getChildAt(5, 17).orElseThrow());
    }

    @Test
    void scrollbarDragUsesTheViewportAndStopsOnRelease() {
        ScrollableGridPanel<SpriteButton> panel = panel();
        panel.setItems(buttons(10), true);
        MouseButtonEvent press = mouse(53, 17);

        assertTrue(panel.updateScrolling(press));
        assertTrue(panel.mouseDragged(press, 0, 8));
        assertEquals(16, panel.scrollAmount());
        panel.onRelease(press);
        panel.mouseDragged(press, 0, 8);

        assertEquals(16, panel.scrollAmount());
        assertFalse(panel.updateScrolling(mouse(53, 1)));
    }

    private ScrollableGridPanel<SpriteButton> panel() {
        // Layout and input checks do not request glyphs from the font provider.
        return new ScrollableGridPanel<>(new Font(null), 0, 0, 62, 48, 16, Component.empty());
    }

    private List<SpriteButton> buttons(int count) {
        ButtonSprites sprites = ButtonSprites.forButton(Identifier.fromNamespaceAndPath("test", "item"));

        return IntStream.range(0, count).<SpriteButton>mapToObj(index -> new SpriteButton(
                0, 0, 16, 16, Component.literal(Integer.toString(index)), sprites, button -> {}) {
            @Override
            public boolean isMouseOver(double mouseX, double mouseY) {
                // Native hit testing reads live client input state on 26.4.
                return isActive() && mouseX >= getX() && mouseX < getRight()
                        && mouseY >= getY() && mouseY < getBottom();
            }
        }).toList();
    }

    private MouseButtonEvent mouse(double x, double y) {
        return new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
    }
}
