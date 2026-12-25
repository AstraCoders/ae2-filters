package com.lucasmellof.ae2filters.menu;

import com.lucasmellof.ae2filters.item.FilterCardItem;

import net.minecraft.world.entity.player.Player;

import appeng.api.implementations.menuobjects.ItemMenuHost;
import appeng.menu.locator.ItemMenuHostLocator;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class FilterCardHost extends ItemMenuHost<FilterCardItem> {
    public FilterCardHost(FilterCardItem item, Player player, ItemMenuHostLocator locator) {
        super(item, player, locator);
    }
}
