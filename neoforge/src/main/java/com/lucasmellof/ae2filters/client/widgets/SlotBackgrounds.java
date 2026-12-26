package com.lucasmellof.ae2filters.client.widgets;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import appeng.client.gui.AEBaseScreen;
import appeng.util.Icon;
import appeng.client.gui.style.Blitter;

/**
 * AE2's generated backgrounds are plain. Its own screens have the slots painted into their textures.
 */
public class SlotBackgrounds {

    private SlotBackgrounds() {
    }

    public static void draw(GuiGraphicsExtractor graphics, AEBaseScreen<?> screen) {
        for (var slot : screen.getMenu().slots) {
            if (slot.isActive()) {
                Blitter.icon(Icon.SLOT_BACKGROUND)
                        .dest(screen.getGuiLeft() + slot.x - 1, screen.getGuiTop() + slot.y - 1)
                        .blit(graphics);
            }
        }
    }
}
