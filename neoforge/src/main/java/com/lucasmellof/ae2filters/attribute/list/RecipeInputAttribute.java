package com.lucasmellof.ae2filters.attribute.list;

import java.util.stream.Stream;

import com.lucasmellof.ae2filters.attribute.AttributeType;
import com.lucasmellof.ae2filters.attribute.FilterAttribute;
import com.mojang.serialization.MapCodec;

import com.lucasmellof.ae2filters.Constants;
import com.lucasmellof.ae2filters.filter.GameData;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.recipes.handlers.ChargerRecipe;
import appeng.recipes.handlers.InscriberRecipe;
import appeng.recipes.transform.TransformRecipe;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 25/12/2026
 */
public record RecipeInputAttribute(Identifier recipeType) implements FilterAttribute {

    public static final MapCodec<RecipeInputAttribute> MAP_CODEC = Identifier.CODEC.fieldOf("value")
            .xmap(RecipeInputAttribute::new, RecipeInputAttribute::recipeType);

    public static Stream<RecipeInputAttribute> of(AEKey key) {
        return BuiltInRegistries.RECIPE_TYPE.keySet().stream()
                .sorted()
                .map(RecipeInputAttribute::new)
                .filter(attribute -> attribute.matches(key));
    }

    @Override
    public AttributeType type() {
        return AttributeType.RECIPE_INPUT;
    }

    @Override
    public boolean matches(AEKey key) {
        if (!(key instanceof AEItemKey item)) {
            return false;
        }
        var type = BuiltInRegistries.RECIPE_TYPE.getOptional(recipeType);
        var recipes = GameData.current().map(GameData::recipes).orElse(null);
        return type.isPresent() && recipes != null
                && isIngredient(recipes, type.get(), item.getReadOnlyStack());
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static boolean isIngredient(RecipeManager recipes, RecipeType<?> type, ItemStack stack) {
        for (var holder : recipes.recipeMap().byType((RecipeType) type)) {
            var recipe = ((RecipeHolder<?>) holder).value();
            if (inputs(recipe).anyMatch(ingredient -> ingredient.test(stack))) {
                return true;
            }
        }
        return false;
    }

    private static Stream<Ingredient> inputs(Recipe<?> recipe) {
        // AE2 machine recipes opt out of vanilla recipe placement.
        return switch (recipe) {
            case ChargerRecipe charger -> Stream.of(charger.ingredient());
            case InscriberRecipe inscriber -> Stream.concat(Stream.of(inscriber.getMiddleInput()),
                    Stream.concat(inscriber.getTopOptional().stream(), inscriber.getBottomOptional().stream()));
            case TransformRecipe transform -> transform.ingredients().stream();
            default -> recipe.placementInfo().ingredients().stream();
        };
    }

    @Override
    public Component describe() {
        var name = Component.translatableWithFallback(recipeType.toLanguageKey("ae2filters.recipe_type"),
                recipeType.toString());
        return Constants.text("attribute.recipe_input", name);
    }
}
