package dev.bvengo.modcore.client.ui;

import dev.bvengo.modcore.client.compat.ResourceIds;
import com.mojang.blaze3d.platform.InputConstants;
//? if >=1.21.9 {
import com.mojang.blaze3d.platform.cursor.CursorTypes;
//?}
import dev.bvengo.modcore.client.render.GuiSprites;
import dev.bvengo.modcore.client.compat.WidgetGeometry;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=1.21.4 {
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractScrollArea;
//?}
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** A labelled, clipped grid with smooth scrolling and hit testing limited to its viewport. */
public class ScrollableGridPanel<T extends AbstractWidget> extends
        //? if >=1.21.4 {
        AbstractContainerWidget
        //?} else {
        /*LegacyScrollContainer
        *///?}
        {
    private static final int PADDING = 4;
    private static final int TITLE_HEIGHT = 12;
    private static final Identifier SCROLLER = ResourceIds.minecraft("widget/scroller");
    private static final Identifier TRACK = ResourceIds.minecraft("widget/scroller_background");

    private final int cellSize;
    private final CenteredTextWidget title;
    private List<T> items = List.of();
    private boolean draggingScrollbar;

    public ScrollableGridPanel(Font font, int x, int y, int width, int height,
            int cellSize, Component label) {
        //? if >=26.1 {
        super(x, y, width, height, label, AbstractScrollArea.defaultSettings(cellSize));
        //?} else {
        /*super(x, y, width, height, label);
        *///?}
        if (cellSize <= 0) {
            throw new IllegalArgumentException("Cell size must be positive");
        }
        this.cellSize = cellSize;
        title = new CenteredTextWidget(x, y, width, TITLE_HEIGHT, label, font);
    }

    //? if <26.1 {
    /*@Override
    protected double scrollRate() {
        return cellSize;
    }

    private int scrollbarWidth() {
        return SCROLLBAR_WIDTH;
    }

    private boolean scrollable() {
        return maxScrollAmount() > 0;
    }
    *///?}

    /** Replaces the contents and clamps any retained scroll position to the new range. */
    public void setItems(List<T> items, boolean resetScroll) {
        this.items = List.copyOf(items);
        if (getFocused() != null && !this.items.contains(getFocused())) {
            setFocused((GuiEventListener) null);
        }
        setScrollAmount(resetScroll ? 0 : scrollAmount());
        positionItems();
    }

    private int viewportTop() {
        return getY() + TITLE_HEIGHT + PADDING;
    }

    private GridMetrics metrics() {
        int contentWidth = Math.max(0, width - PADDING * 2 - scrollbarWidth());
        int contentHeight = Math.max(0, height - TITLE_HEIGHT - PADDING);

        return new GridMetrics(contentWidth, contentHeight, cellSize);
    }

    @Override
    public List<T> children() {
        positionItems();
        return items;
    }

    private void positionItems() {
        GridMetrics grid = metrics();
        int left = getX() + PADDING + grid.centringOffset();
        int top = viewportTop() - (int) scrollAmount();

        for (int index = 0; index < items.size(); index++) {
            int x = left + index % grid.columns() * cellSize;
            int y = top + index / grid.columns() * cellSize;
            WidgetGeometry.bounds(items.get(index), cellSize, cellSize, x, y);
        }
    }

    @Override
    public Optional<GuiEventListener> getChildAt(double x, double y) {
        if (y < viewportTop() || y >= (getY() + height) || x < getX() + PADDING || x >= scrollBarX()) {
            return Optional.empty();
        }
        return super.getChildAt(x, y);
    }

    @Override
    public void setFocused(GuiEventListener listener) {
        super.setFocused(listener);
        int index = listener == null ? -1 : items.indexOf(listener);
        if (index >= 0) {
            GridMetrics grid = metrics();
            int top = index / grid.columns() * cellSize;
            if (top < scrollAmount()) {
                setScrollAmount(top);
            } else if (top + cellSize > scrollAmount() + grid.height()) {
                setScrollAmount(top + cellSize - grid.height());
            }
        }
    }

    @Override
    protected int contentHeight() {
        return metrics().contentHeight(items.size());
    }

    @Override
    public int maxScrollAmount() {
        return metrics().maxScroll(items.size());
    }

    @Override
    protected int scrollBarX() {
        return (getX() + width) - scrollbarWidth() - PADDING;
    }

    @Override
    protected int scrollerHeight() {
        int viewportHeight = metrics().height();
        int contentHeight = Math.max(1, contentHeight());
        int proportionalHeight = (int) ((long) viewportHeight * viewportHeight / contentHeight);

        return Math.min(viewportHeight, Math.max(16, proportionalHeight));
    }

    @Override
    public int scrollBarY() {
        int travel = metrics().height() - scrollerHeight();
        int offset = maxScrollAmount() == 0 ? 0 : (int) (scrollAmount() * travel / maxScrollAmount());

        return viewportTop() + offset;
    }

    protected boolean isOverScrollbar(double x, double y) {
        return x >= scrollBarX() && x < scrollBarX() + scrollbarWidth()
                && y >= viewportTop() && y < (getY() + height);
    }

    @Override
    //? if >=1.21.9 {
    public boolean updateScrolling(MouseButtonEvent event) {
        int button = event.button();
        double mouseX = event.x();
        double mouseY = event.y();
    //?} else {
    /*public boolean updateScrolling(double mouseX, double mouseY, int button) {
    *///?}
        draggingScrollbar = button == InputConstants.MOUSE_BUTTON_LEFT
                && scrollable() && isOverScrollbar(mouseX, mouseY);
        if (draggingScrollbar && (mouseY < scrollBarY() || mouseY >= scrollBarY() + scrollerHeight())) {
            int travel = metrics().height() - scrollerHeight();
            double fraction = (mouseY - viewportTop() - scrollerHeight() / 2.0) / Math.max(1, travel);
            setScrollAmount(fraction * maxScrollAmount());
        }

        return draggingScrollbar;
    }

    @Override
    //? if >=1.21.9 {
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
    //?} else {
    /*public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
    *///?}
        if (draggingScrollbar) {
            int travel = Math.max(1, metrics().height() - scrollerHeight());
            setScrollAmount(scrollAmount() + deltaY * maxScrollAmount() / travel);
            return true;
        }

        //? if >=1.21.9 {
        return super.mouseDragged(event, deltaX, deltaY);
        //?} else {
        /*return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        *///?}
    }

    @Override
    //? if >=1.21.9 {
    public void onRelease(MouseButtonEvent event) {
    //?} else {
    /*public void onRelease(double mouseX, double mouseY) {
    *///?}
        draggingScrollbar = false;
        //? if >=1.21.9 {
        super.onRelease(event);
        //?} else {
        /*super.onRelease(mouseX, mouseY);
        *///?}
    }

    private void drawGridScrollbar(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        GuiSprites.draw(graphics, TRACK, scrollBarX(), viewportTop(), scrollbarWidth(), metrics().height());
        GuiSprites.draw(graphics, SCROLLER, scrollBarX(), scrollBarY(), scrollbarWidth(), scrollerHeight());
        //? if >=1.21.9 {
        if (isOverScrollbar(mouseX, mouseY)) {
            graphics.requestCursor(scrollable()
                    ? (draggingScrollbar ? CursorTypes.RESIZE_NS : CursorTypes.POINTING_HAND)
                    : CursorTypes.NOT_ALLOWED);
        }
        //?}
    }

    @Override
    //? if >=26.4 {
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
    //?} else if >=1.20 {
    /*public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
    *///?} else {
    /*public void extractWidgetRenderState(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
        dev.bvengo.modcore.client.render.LegacyGuiGraphics graphics = new dev.bvengo.modcore.client.render.LegacyGuiGraphics(pose);
    *///?}
        WidgetGeometry.bounds(title, width, TITLE_HEIGHT, getX(), getY());
        //? if >=26.4 {
        title.extractRenderState(graphics);
        //?} else if >=1.20 {
        /*title.extractRenderState(graphics, mouseX, mouseY, delta);
        *///?} else {
        /*title.extractRenderState(graphics.pose(), mouseX, mouseY, delta);
        *///?}
        drawGridScrollbar(graphics, mouseX, mouseY);
        positionItems();

        if (metrics().width() == 0 || metrics().height() == 0) {
            return;
        }
        graphics.enableScissor(getX() + PADDING, viewportTop(), scrollBarX(), (getY() + height));
        try {
            for (T item : items) {
                if (WidgetGeometry.bottom(item) > viewportTop() && WidgetGeometry.y(item) < (getY() + height)) {
                    //? if >=26.4 {
                    item.extractRenderState(graphics);
                    //?} else if >=1.20 {
                    /*item.extractRenderState(graphics, mouseX, mouseY, delta);
                    *///?} else {
                    /*item.extractRenderState(graphics.pose(), mouseX, mouseY, delta);
                    *///?}
                }
            }
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
