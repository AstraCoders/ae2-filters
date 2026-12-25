package com.lucasmellof.ae2filters.attribute.list;

import java.util.Optional;
import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.WrittenBookContent;

import appeng.api.stacks.AEKey;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record BookAuthorAttribute(String author) implements FilterAttribute {

    public static final MapCodec<BookAuthorAttribute> MAP_CODEC = Codec.string(1, 256).fieldOf("value")
            .xmap(BookAuthorAttribute::new, BookAuthorAttribute::author);

    public static Stream<BookAuthorAttribute> of(AEKey key) {
        return authorOf(key).map(BookAuthorAttribute::new).stream();
    }

    private static Optional<String> authorOf(AEKey key) {
        return Optional.ofNullable(key.get(DataComponents.WRITTEN_BOOK_CONTENT))
                .map(WrittenBookContent::author)
                .filter(author -> !author.isEmpty() && author.length() <= 256);
    }

    @Override
    public AttributeType type() {
        return AttributeType.BOOK_AUTHOR;
    }

    @Override
    public boolean matches(AEKey key) {
        return authorOf(key).filter(author::equals).isPresent();
    }

    @Override
    public Component describe() {
        return Constants.text("attribute.book_author", author);
    }
}
