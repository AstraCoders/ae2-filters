package com.lucasmellof.ae2filters.attribute.list;

import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record ColorAttribute(DyeColor color) implements FilterAttribute {

    public static final MapCodec<ColorAttribute> MAP_CODEC = DyeColor.CODEC.fieldOf("value")
            .xmap(ColorAttribute::new, ColorAttribute::color);

    public static Stream<ColorAttribute> of(AEKey key) {
        return Stream.of(DyeColor.values()).map(ColorAttribute::new).filter(attribute -> attribute.matches(key));
    }

    @Override
    public AttributeType type() {
        return AttributeType.COLOR;
    }

    @Override
    public boolean matches(AEKey key) {
        return isTagged(key, "dyed/") || isTagged(key, "dyes/");
    }

    private boolean isTagged(AEKey key, String prefix) {
        return new TagAttribute(ResourceLocation.fromNamespaceAndPath("c", prefix + color.getName())).matches(key);
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.color", Component.translatable("color.minecraft." + color.getName()));
    }
}
