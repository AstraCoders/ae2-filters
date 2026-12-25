package com.lucasmellof.ae2filters.item;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.ModContent;
import com.lucasmellof.ae2filters.filter.CardRule;
import com.lucasmellof.ae2filters.menu.ListCardMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class ListCardItem extends FilterCardItem {

    public static final int SLOTS = 18;

    public ListCardItem(Properties properties) {
        super(properties);
    }

    public static ListFilterConfig configOf(ItemStack stack) {
        return stack.getOrDefault(ModContent.LIST_FILTER.get(), ListFilterConfig.DEFAULT);
    }

    public static void setConfig(ItemStack stack, ListFilterConfig config) {
        if (config.equals(ListFilterConfig.DEFAULT)) {
            stack.remove(ModContent.LIST_FILTER.get());
        } else {
            stack.set(ModContent.LIST_FILTER.get(), config);
        }
    }

    /** List cards nest only one level deep, or copying a card into itself would grow its data exponentially. */
    public static boolean isAllowedEntry(AEKey key) {
        return !isListCard(key)
                || configOf(((AEItemKey) key).getReadOnlyStack()).entries().stream()
                        .filter(Objects::nonNull)
                        .noneMatch(entry -> isListCard(entry.what()));
    }

    private static boolean isListCard(AEKey key) {
        return key instanceof AEItemKey item && item.getItem() instanceof ListCardItem;
    }

    private static Optional<CardRule> compileNested(AEKey key) {
        return key instanceof AEItemKey item && item.getItem() instanceof FilterCardItem card
                ? card.compile(item.toStack())
                : Optional.empty();
    }

    private static Object identity(AEKey key, boolean matchComponents) {
        return matchComponents ? key : key.getPrimaryKey();
    }

    @Override
    public Optional<CardRule> compile(ItemStack stack) {
        var config = configOf(stack);
        if (config.entries().isEmpty()) {
            return Optional.empty();
        }

        var keys = new HashSet<>();
        var cards = new ArrayList<CardRule>();
        for (var entry : config.entries()) {
            if (entry != null) {
                compileNested(entry.what())
                        .ifPresentOrElse(cards::add, () -> keys.add(identity(entry.what(), config.matchComponents())));
            }
        }
        return Optional.of(new CardRule(
                key -> keys.contains(identity(key, config.matchComponents()))
                        || cards.stream().anyMatch(card -> card.accepts(key)),
                config.deny()));
    }

    @Override
    protected MenuType<?> menuType() {
        return ListCardMenu.TYPE;
    }

    @Override
    protected List<Component> describe(ItemStack stack) {
        var config = configOf(stack);
        if (config.entries().isEmpty()) {
            return List.of();
        }
        var lines = new ArrayList<Component>();
        lines.add(Constants.text(config.deny() ? "list.deny" : "list.allow"));
        config.entries().stream()
                .filter(Objects::nonNull)
                .map(GenericStack::what)
                .map(what -> Component.literal("- ").append(what.getDisplayName()))
                .forEach(lines::add);
        return lines;
    }
}
