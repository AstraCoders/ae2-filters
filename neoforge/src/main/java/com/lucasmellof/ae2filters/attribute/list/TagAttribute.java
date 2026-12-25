package com.lucasmellof.ae2filters.attribute.list;

import java.util.Comparator;
import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record TagAttribute(ResourceLocation tag) implements FilterAttribute {

    public static final MapCodec<TagAttribute> MAP_CODEC = ResourceLocation.CODEC.fieldOf("value")
            .xmap(TagAttribute::new, TagAttribute::tag);

    public static Stream<TagAttribute> of(AEKey key) {
        return tagsOf(key).sorted(Comparator.comparing(ResourceLocation::toString)).map(TagAttribute::new);
    }

    static Stream<ResourceLocation> tagsOf(AEKey key) {
        return switch (key) {
            case AEItemKey item -> item.getItem().builtInRegistryHolder().tags().map(TagKey::location);
            case AEFluidKey fluid -> fluid.getFluid().builtInRegistryHolder().tags().map(TagKey::location);
            default -> Stream.empty();
        };
    }

    @Override
    public AttributeType type() {
        return AttributeType.TAG;
    }

    @Override
    public boolean matches(AEKey key) {
        return switch (key) {
            case AEItemKey item -> item.isTagged(TagKey.create(Registries.ITEM, tag));
            case AEFluidKey fluid -> fluid.isTagged(TagKey.create(Registries.FLUID, tag));
            default -> false;
        };
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.tag", "#" + tag);
    }
}
