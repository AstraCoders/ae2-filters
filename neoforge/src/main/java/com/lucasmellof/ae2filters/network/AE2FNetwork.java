package com.lucasmellof.ae2filters.network;

import com.lucasmellof.ae2filters.network.packets.SetAttributeRulesPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public class AE2FNetwork {
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(SetAttributeRulesPayload.TYPE, SetAttributeRulesPayload.STREAM_CODEC,
                SetAttributeRulesPayload::handle);
    }
}
