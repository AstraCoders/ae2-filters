package com.lucasmellof.ae2filters.client.widgets;

import net.minecraft.client.gui.GuiGraphics;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.Icon;

/**
 * AE2's generated backgrounds are plain. Its own screens have the slots painted into their textures.
 */
public class SlotBackgrounds {

    private SlotBackgrounds() {
    }

    public static void draw(GuiGraphics graphics, AEBaseScreen<?> screen) {
        for (var slot : screen.getMenu().slots) {
            if (slot.isActive()) {
                Icon.SLOT_BACKGROUND.getBlitter()
                        .dest(screen.getGuiLeft() + slot.x - 1, screen.getGuiTop() + slot.y - 1)
                        .blit(graphics);
            }
        }
    }
}
