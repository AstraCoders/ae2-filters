package com.lucasmellof.ae2filters.item;

import appeng.api.stacks.AEKey;
import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.attribute.AttributeRule;
import com.lucasmellof.ae2filters.filter.CardRule;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public enum MatchMode implements StringRepresentable {
    /** Allow keys with at least one of the attributes. */
    ANY,
    /** Allow keys with all of the attributes. */
    ALL,
    /** Reject keys with at least one of the attributes. */
    NONE;

    public static final Codec<MatchMode> CODEC = StringRepresentable.fromEnum(MatchMode::values);

    private final String id = name().toLowerCase(Locale.ROOT);

    public CardRule combine(List<AttributeRule> rules) {
        Predicate<AEKey> any = key -> rules.stream().anyMatch(rule -> rule.matches(key));
        return switch (this) {
            case ANY -> CardRule.allow(any);
            case ALL -> CardRule.allow(key -> rules.stream().allMatch(rule -> rule.matches(key)));
            case NONE -> CardRule.deny(any);
        };
    }

    public MatchMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public Component describe() {
        return Constants.text("match_mode." + id);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
