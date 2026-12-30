package com.direwolf20.justdirethings.compat.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Restores the pre-26.4 screen hooks that took mouse position and partial tick. */
public abstract class LegacyScreen extends Screen {
    protected LegacyScreen(Component title) {
        super(title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        extractRenderState(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }

    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        extractBackground(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }

    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(graphics);
    }
}
