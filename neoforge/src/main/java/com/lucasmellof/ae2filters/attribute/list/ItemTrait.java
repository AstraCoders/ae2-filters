package com.lucasmellof.ae2filters.attribute.list;

import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import com.lucasmellof.ae2filters.filter.GameData;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.ComposterBlock;
import net.neoforged.neoforge.capabilities.Capabilities;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public enum ItemTrait implements FilterAttribute, StringRepresentable {
    PLACEABLE(stack -> stack.getItem() instanceof BlockItem),
    EDIBLE(stack -> stack.has(DataComponents.FOOD)),
    EQUIPPABLE(ItemTrait::isEquippable),
    UNSTACKABLE(stack -> stack.getMaxStackSize() == 1),
    FUEL(stack -> GameData.current().map(data -> stack.getBurnTime(null, data.fuelValues()) > 0).orElse(false)),
    COMPOSTABLE(stack -> ComposterBlock.getValue(stack) > 0),
    FLUID_CONTAINER(stack -> ItemAccess.forStack(stack.copy()).getCapability(Capabilities.Fluid.ITEM) != null),
    ENCHANTED(stack -> !EnchantmentHelper.getEnchantmentsForCrafting(stack).isEmpty()),
    MAX_ENCHANTED(ItemTrait::hasMaxedEnchantment),
    RENAMED(stack -> stack.has(DataComponents.CUSTOM_NAME)),
    DAMAGED(ItemStack::isDamaged),
    BADLY_DAMAGED(stack -> stack.isDamaged() && stack.getDamageValue() * 4 > stack.getMaxDamage() * 3);

    public static final MapCodec<ItemTrait> MAP_CODEC = StringRepresentable.fromEnum(ItemTrait::values)
            .fieldOf("value");

    private final String id = name().toLowerCase(Locale.ROOT);
    private final Predicate<ItemStack> test;

    ItemTrait(Predicate<ItemStack> test) {
        this.test = test;
    }

    public static Stream<ItemTrait> of(AEKey key) {
        return Stream.of(values()).filter(trait -> trait.matches(key));
    }

    private static boolean isEquippable(ItemStack stack) {
        var equipable = stack.get(DataComponents.EQUIPPABLE);
        return equipable != null && equipable.slot().getType() != EquipmentSlot.Type.HAND;
    }

    private static boolean hasMaxedEnchantment(ItemStack stack) {
        return EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet().stream()
                .anyMatch(entry -> entry.getIntValue() >= entry.getKey().value().getMaxLevel());
    }

    @Override
    public AttributeType type() {
        return AttributeType.TRAIT;
    }

    @Override
    public boolean matches(AEKey key) {
        return key instanceof AEItemKey item && test.test(item.getReadOnlyStack());
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.trait." + id);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
