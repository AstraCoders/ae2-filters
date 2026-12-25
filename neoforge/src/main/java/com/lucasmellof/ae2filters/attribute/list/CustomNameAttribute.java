package com.lucasmellof.ae2filters.attribute.list;

import java.util.Optional;
import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record CustomNameAttribute(String name) implements FilterAttribute {

    public static final MapCodec<CustomNameAttribute> MAP_CODEC = Codec.string(1, 256).fieldOf("value")
            .xmap(CustomNameAttribute::new, CustomNameAttribute::name);

    public static Stream<CustomNameAttribute> of(AEKey key) {
        return nameOf(key).map(CustomNameAttribute::new).stream();
    }

    private static Optional<String> nameOf(AEKey key) {
        return Optional.ofNullable(key.get(DataComponents.CUSTOM_NAME))
                .map(Component::getString)
                .filter(name -> !name.isEmpty() && name.length() <= 256);
    }

    @Override
    public AttributeType type() {
        return AttributeType.CUSTOM_NAME;
    }

    @Override
    public boolean matches(AEKey key) {
        return nameOf(key).filter(name::equals).isPresent();
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.custom_name", name);
    }
}
