package com.lucasmellof.ae2filters.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lucasmellof.ae2filters.ModContent;
import com.lucasmellof.ae2filters.filter.CardRule;
import com.lucasmellof.ae2filters.menu.AttributeCardMenu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class AttributeCardItem extends FilterCardItem {

    public AttributeCardItem(Properties properties) {
        super(properties);
    }

    public static AttributeFilterConfig configOf(ItemStack stack) {
        return stack.getOrDefault(ModContent.ATTRIBUTE_FILTER.get(), AttributeFilterConfig.DEFAULT);
    }

    public static void setConfig(ItemStack stack, AttributeFilterConfig config) {
        if (config.equals(AttributeFilterConfig.DEFAULT)) {
            stack.remove(ModContent.ATTRIBUTE_FILTER.get());
        } else {
            stack.set(ModContent.ATTRIBUTE_FILTER.get(), config);
        }
    }

    @Override
    public Optional<CardRule> compile(ItemStack stack) {
        var config = configOf(stack);
        return config.rules().isEmpty() ? Optional.empty() : Optional.of(config.mode().combine(config.rules()));
    }

    @Override
    protected MenuType<?> menuType() {
        return AttributeCardMenu.TYPE;
    }

    @Override
    protected List<Component> describe(ItemStack stack) {
        var config = configOf(stack);
        if (config.rules().isEmpty()) {
            return List.of();
        }
        var lines = new ArrayList<Component>();
        lines.add(config.mode().describe());
        config.rules().forEach(rule -> lines.add(Component.literal("- ").append(rule.describe())));
        return lines;
    }
}
