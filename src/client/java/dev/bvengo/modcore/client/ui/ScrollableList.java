package dev.bvengo.modcore.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;

/** A top-aligned, bounded row list with an inset scrollbar and public entry operations. */
public class ScrollableList<E extends ContainerObjectSelectionList.Entry<E>> extends ContainerObjectSelectionList<E> {
    private final int preferredRowWidth;
    private final int horizontalMargin;
    private final int scrollbarInset;

    public ScrollableList(Minecraft minecraft, int width, int height, int y,
            int rowHeight, int preferredRowWidth, int horizontalMargin, int scrollbarInset) {
        //? if >=1.20.3 {
        super(minecraft, width, height, y, rowHeight);
        //?} else {
        /*super(minecraft, width, height, y, y + height, rowHeight);
        *///?}
        this.preferredRowWidth = preferredRowWidth;
        this.horizontalMargin = horizontalMargin;
        this.scrollbarInset = scrollbarInset;
        centerListVertically = false;
    }

    @Override
    public int getRowWidth() {
        return Math.min(preferredRowWidth, Math.max(0, width - horizontalMargin));
    }

    @Override
    //? if >=1.21.4 {
    protected int scrollBarX() {
        return Math.min(super.scrollBarX(), getX() + width - scrollbarInset);
    }
    //?} else {
    /*protected int getScrollbarPosition() {
        //? if >=1.20.3 {
        return Math.min(super.getScrollbarPosition(), getX() + width - scrollbarInset);
        //?} else {
        return Math.min(super.getScrollbarPosition(), x1 - scrollbarInset);
        //?}
    }
    *///?}

    public void addWidgetEntry(E entry) {
        addEntry(entry);
    }

    //? if >=1.20 {
    @Override
    public void clearEntries() {
        super.clearEntries();
    }
    //?}
}
