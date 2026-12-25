package com.lucasmellof.ae2filters.network.packets;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.attribute.AttributeRule;
import com.lucasmellof.ae2filters.item.AttributeFilterConfig;
import com.lucasmellof.ae2filters.menu.AttributeCardMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record SetAttributeRulesPayload(int containerId, List<AttributeRule> rules) implements CustomPacketPayload {

    public static final Type<SetAttributeRulesPayload> TYPE = new Type<>(Constants.id("set_attribute_rules"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetAttributeRulesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    SetAttributeRulesPayload::containerId,
                    ByteBufCodecs.fromCodecWithRegistries(
                            AttributeRule.CODEC.sizeLimitedListOf(AttributeFilterConfig.MAX_RULES)),
                    SetAttributeRulesPayload::rules,
                    SetAttributeRulesPayload::new);

    public void handle(IPayloadContext context) {
        if (context.player().containerMenu instanceof AttributeCardMenu menu && menu.containerId == containerId) {
            menu.setRules(rules);
        }
    }

    @Override
    public Type<SetAttributeRulesPayload> type() {
        return TYPE;
    }
}
