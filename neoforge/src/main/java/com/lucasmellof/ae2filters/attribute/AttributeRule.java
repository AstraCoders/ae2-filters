package com.lucasmellof.ae2filters.attribute;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.network.chat.Component;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record AttributeRule(FilterAttribute attribute, boolean inverted) {

    public static final Codec<AttributeRule> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            AttributeType.ATTRIBUTE_CODEC.fieldOf("attribute").forGetter(AttributeRule::attribute),
            Codec.BOOL.optionalFieldOf("inverted", false).forGetter(AttributeRule::inverted))
            .apply(builder, AttributeRule::new));

    public boolean matches(AEKey key) {
        return attribute.matches(key) != inverted;
    }

    public AttributeRule invert() {
        return new AttributeRule(attribute, !inverted);
    }

    public Component describe() {
        return inverted ? Constants.text("attribute.not", attribute.describe()) : attribute.describe();
    }
}
