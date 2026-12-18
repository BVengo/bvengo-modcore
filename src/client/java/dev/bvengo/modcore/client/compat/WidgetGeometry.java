package dev.bvengo.modcore.client.compat;

import net.minecraft.client.gui.components.AbstractWidget;
import dev.bvengo.modcore.client.mixin.WidgetHeightAccessor;

/** Widget bounds and hover access across native GUI generations. */
public final class WidgetGeometry {
    private WidgetGeometry() {
    }

    public static int x(AbstractWidget widget) {
        //? if >=1.19.3 {
        return widget.getX();
        //?} else {
        /*return widget.x;
        *///?}
    }

    public static int y(AbstractWidget widget) {
        //? if >=1.19.3 {
        return widget.getY();
        //?} else {
        /*return widget.y;
        *///?}
    }

    public static int right(AbstractWidget widget) {
        return x(widget) + widget.getWidth();
    }

    public static int bottom(AbstractWidget widget) {
        return y(widget) + widget.getHeight();
    }

    /** Places a widget without depending on newer convenience methods. */
    public static void bounds(AbstractWidget widget, int width, int height, int x, int y) {
        //? if >=1.21.9 {
        widget.setRectangle(width, height, x, y);
        //?} else if >=1.19.3 {
        /*widget.setX(x);
        widget.setY(y);
        widget.setWidth(width);
        ((WidgetHeightAccessor) widget).modcore$setHeight(height);
        *///?} else {
        /*widget.x = x;
        widget.y = y;
        widget.setWidth(width);
        ((WidgetHeightAccessor) widget).modcore$setHeight(height);
        *///?}
    }

    public static boolean hovered(AbstractWidget widget) {
        //? if >=1.19.4 {
        return widget.isHovered();
        //?} else {
        /*return ((WidgetHeightAccessor) widget).modcore$isHovered();
        *///?}
    }
}
