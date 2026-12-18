package dev.bvengo.modcore.client.config;

import dev.bvengo.modcore.client.compat.GuiButtons;
import dev.bvengo.modcore.client.compat.GuiScreens;
import dev.bvengo.modcore.client.compat.TextComponents;
import dev.bvengo.modcore.client.ui.CenteredTextWidget;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;

/** Paged entry point for consumer-owned config screens on every supported GUI. */
public final class ModCoreConfigScreen extends ConfigBaseScreen {
    private static final int ROW_SPACING = 4;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_WIDTH = 200;

    private final Screen parent;
    private int page;

    public ModCoreConfigScreen(Screen parent) {
        super(TextComponents.translatable("bvengomodcore.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(new CenteredTextWidget(0, 8, width, 20, title, font));
        List<ConfigScreenRegistry.Entry> entries = ConfigScreenRegistry.entries();
        int pageSize = Math.max(1, (height - 96) / (BUTTON_HEIGHT + ROW_SPACING));
        int pageCount = Math.max(1, (entries.size() + pageSize - 1) / pageSize);
        page = Math.min(page, pageCount - 1);

        int buttonWidth = Math.min(BUTTON_WIDTH, width - 16);
        int left = (width - buttonWidth) / 2;
        if (entries.isEmpty()) {
            addRenderableWidget(new CenteredTextWidget(8, 40, width - 16, 20,
                    TextComponents.translatable("bvengomodcore.config.empty"), font));
        }

        int start = page * pageSize;
        int end = Math.min(entries.size(), start + pageSize);
        for (int index = start; index < end; index++) {
            ConfigScreenRegistry.Entry entry = entries.get(index);
            int y = 40 + (index - start) * (BUTTON_HEIGHT + ROW_SPACING);
            addRenderableWidget(GuiButtons.builder(entry.title(), button -> GuiScreens.show(minecraft, entry.create(this)))
                    .bounds(left, y, buttonWidth, BUTTON_HEIGHT).build());
        }

        if (pageCount > 1) {
            int navigationWidth = (buttonWidth - ROW_SPACING) / 2;
            Button previous = addRenderableWidget(GuiButtons.builder(TextComponents.translatable("bvengomodcore.config.previous"),
                    button -> changePage(-1)).bounds(left, height - 50, navigationWidth, BUTTON_HEIGHT).build());
            Button next = addRenderableWidget(GuiButtons.builder(TextComponents.translatable("bvengomodcore.config.next"),
                    button -> changePage(1)).bounds(left + navigationWidth + ROW_SPACING, height - 50, navigationWidth, BUTTON_HEIGHT).build());
            previous.active = page > 0;
            next.active = page + 1 < pageCount;
        }

        addRenderableWidget(GuiButtons.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(left, height - 26, buttonWidth, BUTTON_HEIGHT).build());
    }

    private void changePage(int offset) {
        page += offset;
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        GuiScreens.show(minecraft, parent);
    }
}
