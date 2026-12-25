package com.lucasmellof.ae2filters.attribute;

import net.minecraft.network.chat.Component;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public interface FilterAttribute {

    AttributeType type();

    boolean matches(AEKey key);

    Component describe();
}
