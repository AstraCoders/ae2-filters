package com.lucasmellof.ae2filters.attribute.list;

import java.util.Locale;
import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public enum ShulkerFillAttribute implements FilterAttribute, StringRepresentable {
    EMPTY,
    PARTIAL,
    FULL;

    public static final MapCodec<ShulkerFillAttribute> MAP_CODEC = StringRepresentable
            .fromEnum(ShulkerFillAttribute::values).fieldOf("value");

    private final String id = name().toLowerCase(Locale.ROOT);

    public static Stream<ShulkerFillAttribute> of(AEKey key) {
        return Stream.of(values()).filter(attribute -> attribute.matches(key));
    }

    @Override
    public AttributeType type() {
        return AttributeType.SHULKER_FILL;
    }

    @Override
    public boolean matches(AEKey key) {
        return key instanceof AEItemKey item
                && item.getItem() instanceof BlockItem block
                && block.getBlock() instanceof ShulkerBoxBlock
                && fillOf(item) == this;
    }

    private static ShulkerFillAttribute fillOf(AEItemKey item) {
        var contents = item.getReadOnlyStack().getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        var usedSlots = contents.nonEmptyItemCopyStream().count();
        if (usedSlots == 0) {
            return EMPTY;
        }
        var fullSlots = contents.nonEmptyItemCopyStream()
                .filter(stack -> stack.getCount() >= stack.getMaxStackSize())
                .count();
        return fullSlots >= ShulkerBoxBlockEntity.CONTAINER_SIZE ? FULL : PARTIAL;
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.shulker_fill." + id);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
