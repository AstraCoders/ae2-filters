package com.lucasmellof.ae2filters.attribute.list;

import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record ModAttribute(String modId) implements FilterAttribute {

    public static final MapCodec<ModAttribute> MAP_CODEC = Codec.string(1, 64).fieldOf("value")
            .xmap(ModAttribute::new, ModAttribute::modId);

    public static Stream<ModAttribute> of(AEKey key) {
        return Stream.of(new ModAttribute(key.getModId()));
    }

    @Override
    public AttributeType type() {
        return AttributeType.MOD;
    }

    @Override
    public boolean matches(AEKey key) {
        return key.getModId().equals(modId);
    }

    @Override
    public Component describe() {
        var name = ModList.get().getModContainerById(modId)
                .map(mod -> mod.getModInfo().getDisplayName())
                .orElse(modId);
        return Constants.text("attribute.mod", name);
    }
}
