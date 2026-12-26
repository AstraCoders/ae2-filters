package com.lucasmellof.ae2filters.client.screens;

import java.util.List;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.client.widgets.SlotBackgrounds;
import com.lucasmellof.ae2filters.client.widgets.ToolbarButton;
import com.lucasmellof.ae2filters.menu.ListCardMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class ListCardScreen extends AEBaseScreen<ListCardMenu> {

    public ListCardScreen(ListCardMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        addToLeftToolbar(new ToolbarButton(() -> menu.deny
                ? new ToolbarButton.State("deny", tooltip("list.deny"))
                : new ToolbarButton.State("allow", tooltip("list.allow")), menu::toggleDeny));
        addToLeftToolbar(new ToolbarButton(() -> menu.matchComponents
                ? new ToolbarButton.State("data_match", tooltip("list.match_components"))
                : new ToolbarButton.State("data_ignore", tooltip("list.ignore_components")),
                menu::toggleMatchComponents));
        addToLeftToolbar(new ToolbarButton(() -> new ToolbarButton.State("clear", tooltip("clear")), menu::clear));
    }

    private static List<Component> tooltip(String key) {
        return List.of(Constants.text(key), Constants.text(key + ".hint"));
    }

    @Override
    public void drawBG(GuiGraphicsExtractor graphics, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(graphics, offsetX, offsetY, mouseX, mouseY, partialTicks);
        SlotBackgrounds.draw(graphics, this);
    }
}
