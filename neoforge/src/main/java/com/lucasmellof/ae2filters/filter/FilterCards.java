package com.lucasmellof.ae2filters.filter;

import java.util.ArrayList;
import java.util.List;

import com.lucasmellof.ae2filters.item.FilterCardItem;

import net.minecraft.world.item.ItemStack;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.util.prioritylist.IPartitionList;

/**
 * Reads the filter cards installed in a machine or cell.
 */
public final class FilterCards {

    private FilterCards() {
    }

    /** Blank cards contribute nothing, just like an empty config slot. */
    public static List<CardRule> rulesOf(Iterable<ItemStack> upgrades) {
        var rules = new ArrayList<CardRule>();
        for (var stack : upgrades) {
            if (stack.getItem() instanceof FilterCardItem card) {
                card.compile(stack).ifPresent(rules::add);
            }
        }
        return rules;
    }

    /** Adds the installed cards to a machine's own filter. Returns the same list if there are none. */
    public static IPartitionList extend(IPartitionList base, IUpgradeInventory upgrades) {
        var rules = rulesOf(upgrades);
        return rules.isEmpty() ? base : new CardPartitionList(base, rules);
    }
}
