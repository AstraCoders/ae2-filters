package com.lucasmellof.ae2filters.attribute.list;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.google.re2j.Pattern;
import com.google.re2j.PatternSyntaxException;
import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public final class PatternAttribute implements FilterAttribute {

    public static final int MAX_LENGTH = 128;

    public static final MapCodec<PatternAttribute> MAP_CODEC = Codec.string(1, MAX_LENGTH)
            .comapFlatMap(
                    text -> parse(text).map(DataResult::success)
                            .orElseGet(() -> DataResult.error(() -> "Invalid pattern: " + text)),
                    PatternAttribute::text)
            .fieldOf("value");

    private enum Target {
        ID("id"),
        TAG("tag"),
        MOD("mod");

        private final String key;

        Target(String key) {
            this.key = key;
        }
    }

    private final String text;
    private final Target target;
    private final Predicate<String> test;

    private PatternAttribute(String text, Target target, Predicate<String> test) {
        this.text = text;
        this.target = target;
        this.test = test;
    }

    /** Empty if the text isn't a valid pattern. */
    public static Optional<PatternAttribute> parse(String input) {
        var text = input.strip();
        if (text.length() > MAX_LENGTH) {
            return Optional.empty();
        }
        var target = text.startsWith("#") ? Target.TAG : text.startsWith("@") ? Target.MOD : Target.ID;
        var pattern = target == Target.ID ? text : text.substring(1);
        if (pattern.isBlank()) {
            return Optional.empty();
        }

        var isRegex = pattern.length() > 2 && pattern.startsWith("/") && pattern.endsWith("/");
        var test = isRegex ? regex(pattern.substring(1, pattern.length() - 1)) : Optional.of(glob(pattern, target));
        return test.map(predicate -> new PatternAttribute(text, target, predicate));
    }

    private static Optional<Predicate<String>> regex(String regex) {
        // Nested counted repetitions are expanded when compiling, which can use up all memory.
        if (regex.contains("{")) {
            return Optional.empty();
        }
        try {
            return Optional.of(Pattern.compile(regex)::matches);
        } catch (PatternSyntaxException e) {
            return Optional.empty();
        }
    }

    private static Predicate<String> glob(String input, Target target) {
        var glob = input.toLowerCase(Locale.ROOT);
        if (target == Target.MOD || glob.contains(":")) {
            return id -> matchesGlob(glob, id);
        }
        // Without a namespace, any will do.
        return id -> matchesGlob(glob, id.substring(id.indexOf(':') + 1));
    }

    private static boolean matchesGlob(String glob, String value) {
        var g = 0;
        var v = 0;
        var lastStar = -1;
        var starEnd = 0;
        while (v < value.length()) {
            if (g < glob.length() && glob.charAt(g) == '*') {
                lastStar = g++;
                starEnd = v;
            } else if (g < glob.length() && (glob.charAt(g) == '?' || glob.charAt(g) == value.charAt(v))) {
                g++;
                v++;
            } else if (lastStar >= 0) {
                // Let the last star take one more character and try again.
                g = lastStar + 1;
                v = ++starEnd;
            } else {
                return false;
            }
        }
        while (g < glob.length() && glob.charAt(g) == '*') {
            g++;
        }
        return g == glob.length();
    }

    public String text() {
        return text;
    }

    @Override
    public AttributeType type() {
        return AttributeType.PATTERN;
    }

    @Override
    public boolean matches(AEKey key) {
        Stream<String> candidates = switch (target) {
            case ID -> Stream.of(key.getId().toString());
            case TAG -> TagAttribute.tagsOf(key).map(ResourceLocation::toString);
            case MOD -> Stream.of(key.getModId());
        };
        return candidates.anyMatch(test);
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.pattern." + target.key, text);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PatternAttribute pattern && pattern.text.equals(text);
    }

    @Override
    public int hashCode() {
        return text.hashCode();
    }

    @Override
    public String toString() {
        return "PatternAttribute[" + text + "]";
    }
}
