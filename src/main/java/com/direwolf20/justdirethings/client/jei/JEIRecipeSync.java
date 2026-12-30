package com.direwolf20.justdirethings.client.jei;

import net.fabricmc.fabric.api.recipe.v1.sync.SynchronizedRecipes;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/** The mod's recipes the server sent to this client, for JEI. */
public class JEIRecipeSync {
    public static volatile @Nullable SynchronizedRecipes CLIENT_RECIPES;

    public static <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(RecipeType<T> type) {
        SynchronizedRecipes recipes = CLIENT_RECIPES;
        return recipes == null ? List.of() : recipes.getAllOfType(type);
    }
}
