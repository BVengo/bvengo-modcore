package dev.bvengo.modcore.client.config;

import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ModCoreConfigScreen extends Screen {
    private static final int ROW_SPACING = 4;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_WIDTH = 200;

    private final Screen parent;
    private HeaderAndFooterLayout layout;
    private int page;

    public ModCoreConfigScreen(Screen parent) {
        super(Component.translatable("bvengomodcore.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);

        List<ConfigScreenRegistry.Entry> entries = ConfigScreenRegistry.entries();
        int contentHeight = height - layout.getHeaderHeight() - layout.getFooterHeight();
        int pageSize = Math.max(1, (contentHeight - BUTTON_HEIGHT - ROW_SPACING) / (BUTTON_HEIGHT + ROW_SPACING));
        int pageCount = Math.max(1, (entries.size() + pageSize - 1) / pageSize);
        page = Math.min(page, pageCount - 1);

        LinearLayout content = layout.addToContents(LinearLayout.vertical().spacing(ROW_SPACING));
        if (entries.isEmpty()) {
            content.addChild(new StringWidget(Component.translatable("bvengomodcore.config.empty"), font));
        }

        int start = page * pageSize;
        int end = Math.min(entries.size(), start + pageSize);
        for (ConfigScreenRegistry.Entry entry : entries.subList(start, end)) {
            content.addChild(Button.builder(entry.title(), button -> minecraft.setScreenAndShow(entry.create(this)))
                    .width(BUTTON_WIDTH).build());
        }

        if (pageCount > 1) {
            addNavigation(content, pageCount);
        }

        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    private void addNavigation(LinearLayout content, int pageCount) {
        LinearLayout navigation = content.addChild(LinearLayout.horizontal().spacing(ROW_SPACING));
        Button previous = navigation.addChild(Button.builder(Component.translatable("bvengomodcore.config.previous"),
                button -> changePage(-1)).width(98).build());
        Button next = navigation.addChild(Button.builder(Component.translatable("bvengomodcore.config.next"),
                button -> changePage(1)).width(98).build());

        previous.active = page > 0;
        next.active = page < pageCount - 1;
    }

    private void changePage(int offset) {
        page += offset;
        rebuildWidgets();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }
}
