//? if >=1.19.4 {
package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.ResourceIds;
import dev.bvengo.modcore.client.compat.TextComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TabbedPanelTest {
    @Test
    void switchingTabsReplacesActiveWidgetsAndPreservesTheManagerArea() {
        List<AbstractWidget> active = new ArrayList<>();
        TabManager manager = new TabManager(active::add, active::remove);
        TestTab first = new TestTab("First");
        TestTab second = new TestTab("Second");
        ScreenRectangle area = new ScreenRectangle(0, 24, 320, 180);
        manager.setTabArea(area);
        TabbedPanel panel = new TabbedPanel(manager, 320,
                new Component[] {first.getTabTitle(), second.getTabTitle()}, first, second);

        panel.selectTab(0, false);
        panel.selectTab(1, false);

        assertSame(second, manager.getCurrentTab());
        assertEquals(List.of(second.button), active);
        assertEquals(area, second.area);
    }

    @Test
    void anEmptyTabSetFailsBeforeBuildingNavigation() {
        TabManager manager = new TabManager(widget -> {}, widget -> {});

        assertThrows(IllegalArgumentException.class, () -> new TabbedPanel(manager, 320, new Component[0]));
    }

    @Test
    void missingTitlesFailBeforeBuildingNavigation() {
        TabManager manager = new TabManager(widget -> {}, widget -> {});
        TestTab tab = new TestTab("First");

        assertThrows(IllegalArgumentException.class,
                () -> new TabbedPanel(manager, 320, new Component[0], tab));
    }

    private static final class TestTab implements Tab {
        private final SpriteButton button;
        private ScreenRectangle area;

        private TestTab(String title) {
            button = new SpriteButton(0, 0, 20, 20, TextComponents.literal(title),
                    ButtonSprites.forButton(ResourceIds.of("test", "tab")), widget -> {});
        }

        //? if <26.4
        //@Override
        public Component getTabTitle() {
            return button.getMessage();
        }

        //? if >=1.21.11 && <26.4
        //@Override
        public Component getTabExtraNarration() {
            return TextComponents.empty();
        }

        @Override
        public void visitChildren(Consumer<AbstractWidget> consumer) {
            consumer.accept(button);
        }

        @Override
        public void doLayout(ScreenRectangle area) {
            this.area = area;
        }

        //? if >=26.2 {
        @Override
        public Layout getLayout() {
            return LinearLayout.vertical();
        }
        //?}
    }
}
//?}
