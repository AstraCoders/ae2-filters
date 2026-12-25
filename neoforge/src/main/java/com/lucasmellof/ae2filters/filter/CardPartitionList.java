package com.lucasmellof.ae2filters.filter;

import java.util.List;

import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;

import appeng.api.stacks.AEKey;
import appeng.util.prioritylist.IPartitionList;

/**
 * A machine's configured filter combined with the rules of its filter cards.
 * <p>
 * Allowing sources (the config and allowing cards) are combined with OR. Denying cards then remove from the result,
 * which is how AE2 combines view cells too.
 */
public final class CardPartitionList implements IPartitionList {

    private static final int MAX_CACHED_VERDICTS = 4096;

    private final IPartitionList base;
    private final List<CardRule> allowing;
    private final List<CardRule> denying;

    // Attributes may search tags and recipes, while storage asks about the same few keys all the time.
    private final Object2BooleanOpenHashMap<AEKey> verdicts = new Object2BooleanOpenHashMap<>();
    private int verdictsGeneration;

    public CardPartitionList(IPartitionList base, List<CardRule> rules) {
        this.base = base;
        this.allowing = rules.stream().filter(rule -> !rule.veto()).toList();
        this.denying = rules.stream().filter(CardRule::veto).toList();
        this.verdictsGeneration = GameData.generation();
    }

    @Override
    public boolean isListed(AEKey input) {
        var generation = GameData.generation();
        if (generation != verdictsGeneration || verdicts.size() >= MAX_CACHED_VERDICTS) {
            verdicts.clear();
            verdictsGeneration = generation;
        }
        return verdicts.computeIfAbsent(input, this::evaluate);
    }

    private boolean evaluate(AEKey key) {
        for (var rule : denying) {
            if (rule.matches(key)) {
                return false;
            }
        }
        if (onlyDenies() || base.isListed(key)) {
            return true;
        }
        for (var rule : allowing) {
            if (rule.matches(key)) {
                return true;
            }
        }
        return false;
    }

    /** True if nothing asks for specific keys, so everything that isn't denied passes. */
    public boolean onlyDenies() {
        return allowing.isEmpty() && base.isEmpty();
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    /**
     * What a card matches can't be enumerated. AE2 only uses this to find out which key types a filter mentions, and
     * reads "none" as "any type", which is the right answer here.
     */
    @Override
    public Iterable<AEKey> getItems() {
        return List.of();
    }
}
