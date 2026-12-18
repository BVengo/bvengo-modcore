package dev.bvengo.modcore.client.compat;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
//? if >=1.19.3 {
import net.minecraft.client.gui.components.Tooltip;
//?} else {
/*import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
*///?}

/** Setting descriptions on both native-tooltip and earlier GUI versions. */
public final class GuiTooltips {
    //? if <1.19.3 {
    /*private static final Map<AbstractWidget, Component> DESCRIPTIONS = new WeakHashMap<>();
    *///?}

    private GuiTooltips() {
    }

    /** Attaches a description without retaining discarded screen widgets. */
    public static void attach(AbstractWidget widget, Component description) {
        //? if >=1.19.3 {
        widget.setTooltip(Tooltip.create(description));
        //?} else {
        /*DESCRIPTIONS.put(widget, description);
        *///?}
    }

    /** Draws the active description after a legacy screen has rendered its widgets. */
    //? if <1.19.3 {
    /*public static void render(GuiGraphicsExtractor graphics, Screen screen, int mouseX, int mouseY) {
        for (var child : screen.children()) {
            if (child instanceof AbstractWidget widget && widget.isHoveredOrFocused()) {
                Component description = DESCRIPTIONS.get(widget);
                if (description != null) {
                    screen.renderTooltip(graphics.pose(), Minecraft.getInstance().font.split(description,
                            Math.max(100, screen.width / 2)), mouseX, mouseY);
                    return;
                }
            }
        }
    }
    *///?}
}
