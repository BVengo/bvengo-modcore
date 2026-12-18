package dev.bvengo.modcore.client.config;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if <1.21.11 && >=1.20 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import dev.bvengo.modcore.client.compat.GuiTooltips;
import dev.bvengo.modcore.client.render.LegacyGuiGraphics;
*///?}

/** Native background and tooltip callbacks shared by configuration screens. */
public abstract class ConfigBaseScreen extends Screen {
    protected ConfigBaseScreen(Component title) {
        super(title);
    }

    //? if <1.19.4 {
    /*protected void rebuildWidgets() {
        clearWidgets();
        setFocused(null);
        init();
    }
    *///?}

    //? if <1.21.11 && >=1.20 {
    /*@Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        //? if >=1.20.2 {
        renderBackground(graphics, mouseX, mouseY, delta);
        //?} else {
        renderBackground(graphics);
        //?}
        super.render(graphics, mouseX, mouseY, delta);
    }
    *///?} else if <1.20 {
    /*@Override
    public void render(PoseStack pose, int mouseX, int mouseY, float delta) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, delta);
        //? if <1.19.3 {
        GuiTooltips.render(new LegacyGuiGraphics(pose), this, mouseX, mouseY);
        //?}
    }
    *///?}
}
