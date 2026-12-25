package com.lucasmellof.ae2filters.item;

import appeng.api.stacks.GenericStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 * @param entries         one per slot, null for empty slots
 * @param deny            reject the entries instead of allowing them
 * @param matchComponents require enchantments, damage, etc. to be the same too
 */
public record ListFilterConfig(List<@Nullable GenericStack> entries, boolean deny, boolean matchComponents) {

    public static final ListFilterConfig DEFAULT = new ListFilterConfig(List.of(), false, false);

    public static final Codec<ListFilterConfig> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                    GenericStack.FAULT_TOLERANT_NULLABLE_LIST_CODEC
                            .optionalFieldOf("entries", List.of())
                            .forGetter(ListFilterConfig::entries),
                    Codec.BOOL.optionalFieldOf("deny", false).forGetter(ListFilterConfig::deny),
                    Codec.BOOL.optionalFieldOf("match_components", false).forGetter(ListFilterConfig::matchComponents))
            .apply(builder, ListFilterConfig::new));

    public ListFilterConfig {
        if (entries.stream().allMatch(Objects::isNull)) {
            entries = List.of();
        }
    }

    public ListFilterConfig withEntries(List<@Nullable GenericStack> newEntries) {
        return new ListFilterConfig(newEntries, deny, matchComponents);
    }

    public ListFilterConfig toggleDeny() {
        return new ListFilterConfig(entries, !deny, matchComponents);
    }

    public ListFilterConfig toggleMatchComponents() {
        return new ListFilterConfig(entries, deny, !matchComponents);
    }
}
