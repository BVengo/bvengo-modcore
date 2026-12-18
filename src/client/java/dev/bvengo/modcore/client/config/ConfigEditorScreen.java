package dev.bvengo.modcore.client.config;

import dev.bvengo.modcore.client.compat.GuiButtons;
import dev.bvengo.modcore.client.compat.TextComponents;
import dev.bvengo.modcore.client.compat.GuiScreens;
import dev.bvengo.modcore.client.compat.GuiTooltips;
import dev.bvengo.modcore.client.compat.WidgetGeometry;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.locale.Language;

/** Live config editor with categories, search, collapsible groups, resets and undo. */
public class ConfigEditorScreen extends ConfigBaseScreen {
    private final Screen parent;
    private final List<ConfigCategory> categories;
    private final SaveAction save;
    private final Set<String> collapsed = new HashSet<>();
    private final List<OptionWidgets> optionWidgets = new ArrayList<>();
    private final List<AbstractWidget> rowWidgets = new ArrayList<>();
    private int categoryIndex;
    private int page;
    private String search = "";
    private EditBox searchBox;

    /** Creates an editor whose bindings remain live until the consumer saves them. */
    public ConfigEditorScreen(Screen parent, Component title, List<ConfigCategory> categories, SaveAction save) {
        super(title);
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("At least one category is required");
        }

        this.parent = parent;
        this.categories = List.copyOf(categories);
        this.save = save;

        for (ConfigCategory category : categories) {
            for (ConfigGroup group : category.groups()) {
                if (group.initiallyCollapsed()) {
                    collapsed.add(group.key());
                }
            }
        }
    }

    @Override
    protected void init() {
        optionWidgets.clear();
        rowWidgets.clear();
        int tabWidth = (width - 16) / categories.size();
        for (int index = 0; index < categories.size(); index++) {
            int selected = index;
            Button tab = addRenderableWidget(GuiButtons.builder(TextComponents.translatable(categories.get(index).key()), button -> {
                categoryIndex = selected;
                page = 0;
                rebuildWidgets();
            }).bounds(8 + index * tabWidth, 8, tabWidth - 2, 20).build());
            tab.active = index != categoryIndex;
            addDescription(tab, categories.get(index).key());
        }

        searchBox = new EditBox(font, 8, 34, width - 16, 20,
                TextComponents.translatable("bvengomodcore.config.search"));
        //? if >=1.19.4 {
        searchBox.setHint(TextComponents.translatable("bvengomodcore.config.search"));
        //?} else {
        /*searchBox.setSuggestion(search.isEmpty() ? TextComponents.translatable("bvengomodcore.config.search").getString() : null);
        *///?}
        searchBox.setValue(search);
        searchBox.setResponder(value -> {
            search = value;
            //? if <1.19.4 {
            /*searchBox.setSuggestion(value.isEmpty() ? TextComponents.translatable("bvengomodcore.config.search").getString() : null);
            *///?}
            page = 0;
            rowWidgets.forEach(this::removeWidget);
            rowWidgets.clear();
            optionWidgets.clear();
            addRows();
        });
        addRenderableWidget(searchBox);

        addRows();
        addFooter();
    }

    private void addRows() {
        List<Row> rows = visibleRows();
        int pageSize = Math.max(1, (height - 116) / 24);
        int pageCount = Math.max(1, (rows.size() + pageSize - 1) / pageSize);
        page = Math.min(page, pageCount - 1);

        int rowWidth = Math.max(100, width * 2 / 3 - 16);
        int start = page * pageSize;
        int end = Math.min(rows.size(), start + pageSize);
        for (int index = start; index < end; index++) {
            Row row = rows.get(index);
            int y = 62 + (index - start) * 24;
            if (row.option() == null) {
                String prefix = collapsed.contains(row.group().key()) ? "+ " : "- ";
                Button group = GuiButtons.builder(TextComponents.literal(prefix).append(TextComponents.translatable(row.group().key())), button -> {
                    if (!collapsed.remove(row.group().key())) {
                        collapsed.add(row.group().key());
                    }
                    rebuildWidgets();
                }).bounds(8, y, rowWidth, 20).build();
                addDescription(group, row.group().key());
                addRowWidget(group);
                continue;
            }

            ConfigOption<?> option = row.option();
            AbstractWidget control = addRowWidget(option.createWidget(8, y, rowWidth - 48));
            Button reset = addRowWidget(GuiButtons.builder(TextComponents.translatable("bvengomodcore.config.reset"), button -> {
                option.reset();
                rebuildWidgets();
            }).bounds(rowWidth - 36, y, 44, 20).build());
            GuiTooltips.attach(reset, TextComponents.translatable("bvengomodcore.config.reset_setting", TextComponents.translatable(option.key())));
            optionWidgets.add(new OptionWidgets(option, control, reset));
        }

        Button previous = addRowWidget(GuiButtons.builder(TextComponents.translatable("bvengomodcore.config.previous"),
                button -> changePage(-1)).bounds(8, height - 50, 80, 20).build());
        Button next = addRowWidget(GuiButtons.builder(TextComponents.translatable("bvengomodcore.config.next"),
                button -> changePage(1)).bounds(92, height - 50, 80, 20).build());
        previous.active = page > 0;
        next.active = page + 1 < pageCount;
    }

    private <W extends AbstractWidget> W addRowWidget(W widget) {
        rowWidgets.add(widget);
        return addRenderableWidget(widget);
    }

    private void addDescription(AbstractWidget widget, String key) {
        if (Language.getInstance().has(key + ".tooltip")) {
            GuiTooltips.attach(widget, TextComponents.translatable(key + ".tooltip"));
        }
    }

    private List<Row> visibleRows() {
        List<Row> rows = new ArrayList<>();
        String query = search.toLowerCase(Locale.ROOT);
        ConfigCategory category = categories.get(categoryIndex);

        for (ConfigGroup group : category.groups()) {
            boolean groupMatches = TextComponents.translatable(group.key()).getString().toLowerCase(Locale.ROOT).contains(query);
            List<ConfigOption<?>> matching = group.options().stream().filter(option -> query.isEmpty() || groupMatches
                    || TextComponents.translatable(option.key()).getString().toLowerCase(Locale.ROOT).contains(query)
                    || TextComponents.translatable(option.key() + ".tooltip").getString().toLowerCase(Locale.ROOT).contains(query)).toList();
            if (matching.isEmpty()) {
                continue;
            }

            if (!group.key().equals(category.key())) {
                rows.add(new Row(group, null));
            }
            if (!query.isEmpty() || !collapsed.contains(group.key())) {
                matching.forEach(option -> rows.add(new Row(group, option)));
            }
        }

        return rows;
    }

    private void addFooter() {
        int buttonWidth = (width - 24) / 3;
        addRenderableWidget(GuiButtons.builder(TextComponents.translatable("bvengomodcore.config.reset_all"), button -> {
            allOptions().forEach(ConfigOption::reset);
            rebuildWidgets();
        }).bounds(8, height - 26, buttonWidth, 20).build());
        addRenderableWidget(GuiButtons.builder(TextComponents.translatable("bvengomodcore.config.undo"), button -> {
            allOptions().forEach(ConfigOption::undo);
            rebuildWidgets();
        }).bounds(12 + buttonWidth, height - 26, buttonWidth, 20).build());
        addRenderableWidget(GuiButtons.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(16 + buttonWidth * 2, height - 26, buttonWidth, 20).build());
    }

    private List<ConfigOption<?>> allOptions() {
        return categories.stream().flatMap(category -> category.groups().stream())
                .flatMap(group -> group.options().stream()).toList();
    }

    private void changePage(int offset) {
        page += offset;
        rebuildWidgets();
    }

    /** Returns the hovered or focused setting key for consumer preview selection. */
    public String activeOptionKey() {
        return optionWidgets.stream().filter(row -> WidgetGeometry.hovered(row.control()))
                .map(row -> row.option().key()).findFirst().orElseGet(() ->
                        optionWidgets.stream().filter(row -> row.control().isFocused())
                                .map(row -> row.option().key()).findFirst().orElse(""));
    }

    @Override
    public void tick() {
        //? if <1.20 {
        /*searchBox.tick();
        *///?}

        for (OptionWidgets row : optionWidgets) {
            row.control().active = row.option().isAvailable();
            row.reset().active = row.option().isModified() && row.option().isAvailable();
        }
    }

    @Override
    public void onClose() {
        try {
            save.save();
            GuiScreens.show(minecraft, parent);
        } catch (Exception exception) {
            GuiScreens.show(minecraft, new AlertScreen(
                    () -> GuiScreens.show(minecraft, this), TextComponents.translatable("bvengomodcore.config.save_failed"),
                    TextComponents.literal(exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage())));
        }
    }

    /** Persists the live values. A failure keeps the editor available for retry. */
    @FunctionalInterface
    public interface SaveAction {
        void save() throws Exception;
    }

    private record Row(ConfigGroup group, ConfigOption<?> option) {
    }

    private record OptionWidgets(ConfigOption<?> option, AbstractWidget control, Button reset) {
    }
}
