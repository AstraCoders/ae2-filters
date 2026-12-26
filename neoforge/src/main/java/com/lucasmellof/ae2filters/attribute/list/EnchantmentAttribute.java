package com.lucasmellof.ae2filters.attribute.list;

import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.filter.GameData;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record EnchantmentAttribute(Identifier enchantment) implements FilterAttribute {

    public static final MapCodec<EnchantmentAttribute> MAP_CODEC = Identifier.CODEC.fieldOf("value")
            .xmap(EnchantmentAttribute::new, EnchantmentAttribute::enchantment);

    public static Stream<EnchantmentAttribute> of(AEKey key) {
        return enchantmentsOn(key).map(EnchantmentAttribute::new);
    }

    private static Stream<Identifier> enchantmentsOn(AEKey key) {
        if (!(key instanceof AEItemKey item)) {
            return Stream.empty();
        }
        return EnchantmentHelper.getEnchantmentsForCrafting(item.getReadOnlyStack()).keySet().stream()
                .flatMap(holder -> holder.unwrapKey().stream())
                .map(ResourceKey::identifier);
    }

    @Override
    public AttributeType type() {
        return AttributeType.ENCHANTMENT;
    }

    @Override
    public boolean matches(AEKey key) {
        return enchantmentsOn(key).anyMatch(enchantment::equals);
    }

    @Override
    public Component describe() {
        var name = GameData.current()
                .flatMap(data -> data.registries().lookupOrThrow(Registries.ENCHANTMENT).getOptional(enchantment))
                .map(Enchantment::description)
                .orElseGet(() -> Component.literal(enchantment.toString()));
        return Constants.text("attribute.enchantment", name);
    }
}
