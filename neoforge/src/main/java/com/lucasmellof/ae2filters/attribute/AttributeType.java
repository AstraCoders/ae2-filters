package com.lucasmellof.ae2filters.attribute;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.list.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.util.StringRepresentable;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public enum AttributeType implements StringRepresentable {
    TRAIT("trait", ItemTrait.MAP_CODEC, ItemTrait::of),
    MOD("mod", ModAttribute.MAP_CODEC, ModAttribute::of),
    TAG("tag", TagAttribute.MAP_CODEC, TagAttribute::of),
    RECIPE_INPUT("recipe_input", RecipeInputAttribute.MAP_CODEC, RecipeInputAttribute::of),
    COLOR("color", ColorAttribute.MAP_CODEC, ColorAttribute::of),
    ENCHANTMENT("enchantment", EnchantmentAttribute.MAP_CODEC, EnchantmentAttribute::of),
    CONTAINED_FLUID("contained_fluid", ContainedFluidAttribute.MAP_CODEC, ContainedFluidAttribute::of),
    SHULKER_FILL("shulker_fill", ShulkerFillAttribute.MAP_CODEC, ShulkerFillAttribute::of),
    CUSTOM_NAME("custom_name", CustomNameAttribute.MAP_CODEC, CustomNameAttribute::of),
    BOOK_AUTHOR("book_author", BookAuthorAttribute.MAP_CODEC, BookAuthorAttribute::of),
    BOOK_GENERATION("book_generation", BookGenerationAttribute.MAP_CODEC, BookGenerationAttribute::of),
    PATTERN("pattern", PatternAttribute.MAP_CODEC, key -> Stream.empty());

    public static final Codec<FilterAttribute> ATTRIBUTE_CODEC = StringRepresentable.fromEnum(AttributeType::values)
            .dispatch(FilterAttribute::type, type -> type.codec);

    private final String id;
    private final MapCodec<? extends FilterAttribute> codec;
    private final Function<AEKey, Stream<? extends FilterAttribute>> finder;

    AttributeType(String id, MapCodec<? extends FilterAttribute> codec,
            Function<AEKey, Stream<? extends FilterAttribute>> finder) {
        this.id = id;
        this.codec = codec;
        this.finder = finder;
    }

    public static List<FilterAttribute> attributesOf(AEKey key) {
        return Stream.of(values())
                .<FilterAttribute>flatMap(type -> type.finder.apply(key))
                .toList();
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
