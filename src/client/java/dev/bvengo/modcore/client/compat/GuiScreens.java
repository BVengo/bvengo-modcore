package dev.bvengo.modcore.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Displays screens through the native API available on each game version. */
public final class GuiScreens {
    private GuiScreens() {
    }

    /** Opens a screen or returns to the game when the screen is null. */
    public static void show(Minecraft minecraft, Screen screen) {
        //? if >=1.21.11 {
        minecraft.setScreenAndShow(screen);
        //?} else {
        /*minecraft.setScreen(screen);
        *///?}
    }
}
