package com.lucasmellof.ae2filters;

import java.util.List;
import java.util.function.Function;

import com.mojang.serialization.Codec;

import com.lucasmellof.ae2filters.item.AttributeCardItem;
import com.lucasmellof.ae2filters.item.AttributeFilterConfig;
import com.lucasmellof.ae2filters.item.FilterCardItem;
import com.lucasmellof.ae2filters.item.ListCardItem;
import com.lucasmellof.ae2filters.item.ListFilterConfig;
import com.lucasmellof.ae2filters.menu.AttributeCardMenu;
import com.lucasmellof.ae2filters.menu.ListCardMenu;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import appeng.api.storage.cells.IBasicCellItem;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.core.localization.GuiText;
import appeng.items.tools.powered.AbstractPortableCell;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class ModContent {

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MOD_ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister
            .createDataComponents(Registries.DATA_COMPONENT_TYPE, Constants.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU,
            Constants.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ListFilterConfig>> LIST_FILTER = component(
            "list_filter", ListFilterConfig.CODEC);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AttributeFilterConfig>> ATTRIBUTE_FILTER = component(
            "attribute_filter", AttributeFilterConfig.CODEC);

    public static final DeferredItem<ListCardItem> LIST_CARD = card("list_card", ListCardItem::new);
    public static final DeferredItem<AttributeCardItem> ATTRIBUTE_CARD = card("attribute_card",
            AttributeCardItem::new);

    static {
        MENUS.register("list_card", () -> ListCardMenu.TYPE);
        MENUS.register("attribute_card", () -> AttributeCardMenu.TYPE);
    }

    private ModContent() {
    }

    static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        MENUS.register(modBus);
    }

    public static List<FilterCardItem> cards() {
        return ITEMS.getEntries().stream().map(entry -> (FilterCardItem) entry.get()).toList();
    }

    static void registerUpgrades() {
        var ioBuses = GuiText.IOBuses.getTranslationKey();
        for (var card : cards()) {
            Upgrades.add(card, AEParts.IMPORT_BUS, 3, ioBuses);
            Upgrades.add(card, AEParts.EXPORT_BUS, 3, ioBuses);
            Upgrades.add(card, AEParts.STORAGE_BUS, 3);
            Upgrades.add(card, AEParts.FORMATION_PLANE, 3);
            Upgrades.add(card, AEItems.VIEW_CELL, 2);
            for (var item : BuiltInRegistries.ITEM) {
                if (item instanceof IBasicCellItem) {
                    var group = item instanceof AbstractPortableCell ? GuiText.PortableCells : GuiText.StorageCells;
                    Upgrades.add(card, item, 3, group.getTranslationKey());
                }
            }
        }
    }

    private static <T extends FilterCardItem> DeferredItem<T> card(String id, Function<Item.Properties, T> factory) {
        return ITEMS.registerItem(id, factory);
    }

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> component(String id,
            Codec<T> codec) {
        return COMPONENTS.registerComponentType(id, builder -> builder
                .persistent(codec)
                .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(codec)));
    }
}
