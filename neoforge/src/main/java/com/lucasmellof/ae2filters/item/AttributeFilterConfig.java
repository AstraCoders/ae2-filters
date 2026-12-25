package com.lucasmellof.ae2filters.item;

import appeng.menu.guisync.PacketWritable;
import com.lucasmellof.ae2filters.attribute.AttributeRule;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record AttributeFilterConfig(MatchMode mode, List<AttributeRule> rules) implements PacketWritable {

    public static final int MAX_RULES = 32;

    public static final AttributeFilterConfig DEFAULT = new AttributeFilterConfig(MatchMode.ANY, List.of());

    public static final Codec<AttributeFilterConfig> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                    MatchMode.CODEC.optionalFieldOf("mode", MatchMode.ANY).forGetter(AttributeFilterConfig::mode),
                    AttributeRule.CODEC
                            .sizeLimitedListOf(MAX_RULES)
                            .optionalFieldOf("rules", List.of())
                            .forGetter(AttributeFilterConfig::rules))
            .apply(builder, AttributeFilterConfig::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AttributeFilterConfig> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public AttributeFilterConfig(RegistryFriendlyByteBuf buffer) {
        this(STREAM_CODEC.decode(buffer));
    }

    private AttributeFilterConfig(AttributeFilterConfig other) {
        this(other.mode, other.rules);
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf buffer) {
        STREAM_CODEC.encode(buffer, this);
    }

    public AttributeFilterConfig withMode(MatchMode newMode) {
        return new AttributeFilterConfig(newMode, rules);
    }

    public AttributeFilterConfig withRules(List<AttributeRule> newRules) {
        return new AttributeFilterConfig(mode, List.copyOf(newRules));
    }
}
