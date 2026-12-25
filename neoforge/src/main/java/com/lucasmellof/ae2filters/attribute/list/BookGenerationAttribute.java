package com.lucasmellof.ae2filters.attribute.list;

import appeng.api.stacks.AEKey;
import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

import java.util.stream.Stream;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record BookGenerationAttribute(int generation) implements FilterAttribute {

    public static final MapCodec<BookGenerationAttribute> MAP_CODEC = Codec.intRange(0, 3)
            .fieldOf("value")
            .xmap(BookGenerationAttribute::new, BookGenerationAttribute::generation);

    public static Stream<BookGenerationAttribute> of(AEKey key) {
        return Stream.ofNullable(key.get(DataComponents.WRITTEN_BOOK_CONTENT))
                .map(content -> new BookGenerationAttribute(content.generation()));
    }

    @Override
    public AttributeType type() {
        return AttributeType.BOOK_GENERATION;
    }

    @Override
    public boolean matches(AEKey key) {
        var content = key.get(DataComponents.WRITTEN_BOOK_CONTENT);
        return content != null && content.generation() == generation;
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.book_generation", Component.translatable("book.generation." + generation));
    }
}
