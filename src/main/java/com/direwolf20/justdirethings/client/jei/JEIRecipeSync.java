package com.direwolf20.justdirethings.client.jei;

import net.fabricmc.fabric.api.recipe.v1.sync.SynchronizedRecipes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/** The Goo Spread and Fluid Drop recipes the server sent to this client, for JEI. */
public class JEIRecipeSync {
    public static volatile @Nullable SynchronizedRecipes CLIENT_RECIPES;

    public static @Nullable RecipeHolder<?> byKey(ResourceKey<Recipe<?>> key) {
        SynchronizedRecipes recipes = CLIENT_RECIPES;
        return recipes == null ? null : recipes.get(key);
    }

    public static <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(RecipeType<T> type) {
        SynchronizedRecipes recipes = CLIENT_RECIPES;
        return recipes == null ? List.of() : recipes.getAllOfType(type);
    }
}
