//? if <1.21.4 {
/*package dev.bvengo.modcore.client.ui;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

// Bounded scroll and child event routing before Minecraft supplied AbstractContainerWidget.
abstract class LegacyScrollContainer extends AbstractWidget implements ContainerEventHandler {
    private GuiEventListener focused;
    private boolean dragging;
    private double amount;

    protected LegacyScrollContainer(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    //? if <1.19.3 {
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
    //?}

    @Override
    public GuiEventListener getFocused() {
        return focused;
    }

    @Override
    public void setFocused(GuiEventListener listener) {
        if (focused != null) {
            //? if >=1.19.4 {
            focused.setFocused(false);
            //?} else {
            if (((AbstractWidget) focused).isFocused()) {
                focused.changeFocus(true);
            }
            //?}
        }
        focused = listener;
        if (focused != null) {
            //? if >=1.19.4 {
            focused.setFocused(true);
            //?} else {
            if (!((AbstractWidget) focused).isFocused()) {
                focused.changeFocus(true);
            }
            //?}
        }
        //? if <1.19.4 {
        super.setFocused(focused != null);
        //?}
    }

    //? if <1.19.4 {
    @Override
    public boolean changeFocus(boolean forward) {
        return ContainerEventHandler.super.changeFocus(forward);
    }
    //?}

    @Override
    public boolean isDragging() {
        return dragging;
    }

    @Override
    public void setDragging(boolean dragging) {
        this.dragging = dragging;
    }

    public double scrollAmount() {
        return amount;
    }

    public void setScrollAmount(double requested) {
        amount = Math.max(0.0, Math.min(maxScrollAmount(), requested));
    }

    public abstract int maxScrollAmount();

    protected abstract int contentHeight();

    protected abstract double scrollRate();

    protected abstract int scrollBarX();

    protected abstract int scrollBarY();

    protected abstract int scrollerHeight();

    protected abstract boolean isOverScrollbar(double x, double y);

    protected abstract boolean updateScrolling(double x, double y, int button);

    protected static final int SCROLLBAR_WIDTH = 6;

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!active || !visible || !isMouseOver(x, y)) {
            return false;
        }
        if (updateScrolling(x, y, button)) {
            setDragging(true);
            return true;
        }
        return ContainerEventHandler.super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        onRelease(x, y);
        setDragging(false);
        return ContainerEventHandler.super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double deltaX, double deltaY) {
        return ContainerEventHandler.super.mouseDragged(x, y, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return focused != null && focused.keyPressed(key, scanCode, modifiers);
    }

    @Override
    //? if >=1.20.2 {
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
    //?} else {
    public boolean mouseScrolled(double x, double y, double vertical) {
    //?}
        if (!active || !visible || !isMouseOver(x, y)) {
            return false;
        }
        setScrollAmount(amount - vertical * scrollRate());
        return true;
    }
}
*///?}
