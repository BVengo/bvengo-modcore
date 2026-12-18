plugins {
    id("dev.bvengo.modkit.controller")
}

stonecutter.active("26.4-fabric")


stonecutter.parameters {
    if (eval(current.version, "<1.19.3")) {
        replacements.string(true) {
            replace("protected void updateWidgetNarration(", "public void updateNarration(")
            replace("protected void extractWidgetRenderState(", "public void renderButton(")
        }
    }
    if (eval(current.version, "<1.21.11")) {
        replacements.string(true) {
            replace("Identifier", "ResourceLocation")
        }
    }
    if (eval(current.version, "<26.1")) {
        replacements.string(true) {
            if (eval(current.version, "<1.20")) {
                replace("import net.minecraft.client.gui.GuiGraphicsExtractor;", "import dev.bvengo.modcore.client.render.LegacyGuiGraphics;")
                replace("GuiGraphicsExtractor", "LegacyGuiGraphics")
            } else {
                replace("GuiGraphicsExtractor", "GuiGraphics")
            }
            replace("extractWidgetRenderState", if (eval(current.version, "<1.19.4")) "renderButton" else "renderWidget")
            replace("extractContents", if (eval(current.version, "<1.19.4")) "renderButton" else if (eval(current.version, "<1.21.11")) "renderWidget" else "renderContents")
            replace("extractRenderState", "render")
            replace("extractScrollbar", "renderScrollbar")
            if (eval(current.version, ">=1.20")) {
                replace(".fakeItem(", ".renderFakeItem(")
                replace(".centeredText(", ".drawCenteredString(")
                replace(".text(", ".drawString(")
            }
        }
    }
}
