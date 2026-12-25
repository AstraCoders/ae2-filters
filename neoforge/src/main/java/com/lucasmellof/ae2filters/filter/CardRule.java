package com.lucasmellof.ae2filters.filter;

import java.util.function.Predicate;

import appeng.api.stacks.AEKey;

/**
 * What a single configured card contributes to a filter.
 *
 * @param veto if set, matching keys are always rejected, no matter what the other cards or the machine's own config
 *             allow
 */
public record CardRule(Predicate<AEKey> matcher, boolean veto) {

    public static CardRule allow(Predicate<AEKey> matcher) {
        return new CardRule(matcher, false);
    }

    public static CardRule deny(Predicate<AEKey> matcher) {
        return new CardRule(matcher, true);
    }

    public boolean matches(AEKey key) {
        return matcher.test(key);
    }

    /** The verdict of this card when it is the only filter in play. */
    public boolean accepts(AEKey key) {
        return matches(key) != veto;
    }
}
