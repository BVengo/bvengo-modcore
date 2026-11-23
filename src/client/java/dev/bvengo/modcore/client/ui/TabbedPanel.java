package dev.bvengo.modcore.client.ui;

import java.util.Arrays;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
//? if >=26.2 {
import net.minecraft.client.gui.components.tabs.MenuTabBar;
//?}
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/** Composes vanilla tabs with a screen's existing header and footer layout. */
public final class TabbedPanel {
    private final TabManager manager;
    private final TabNavigationBar navigation;

    public TabbedPanel(TabManager manager, int width, Tab... tabs) {
        if (tabs.length == 0) {
            throw new IllegalArgumentException("At least one tab is required");
        }
        this.manager = manager;

        //? if >=26.2 {
        MenuTabBar.Builder builder = MenuTabBar.builder(manager, width);
        Arrays.stream(tabs).forEach(builder::addTab);
        navigation = builder.build();
        //?} else {
        /*navigation = TabNavigationBar.builder(manager, width).addTabs(tabs).build();
        *///?}
    }

    /** Add this widget to the owning screen once during initialisation. */
    public TabNavigationBar widget() {
        return navigation;
    }

    public void selectTab(int index, boolean playSound) {
        navigation.selectTab(index, playSound);
    }

    /** Positions the footer before tab callbacks so conditional buttons can use its coordinates. */
    public void arrange(int width, int height, HeaderAndFooterLayout layout) {
        //? if >=26.2 {
        ((MenuTabBar) navigation).arrangeElements(width);
        //?} else {
        /*navigation.updateWidth(width);
        navigation.arrangeElements();
        *///?}
        int tabBottom = navigation.getRectangle().bottom();
        layout.setHeaderHeight(tabBottom);
        layout.arrangeElements();

        int contentHeight = Math.max(0, height - layout.getFooterHeight() - tabBottom);
        manager.setTabArea(new ScreenRectangle(0, tabBottom, width, contentHeight));
    }
}
