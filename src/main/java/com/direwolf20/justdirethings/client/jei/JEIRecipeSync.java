package com.direwolf20.justdirethings.client.jei;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Collection;

public class JEIRecipeSync {
    public static volatile RecipeMap CLIENT_RECIPES = RecipeMap.EMPTY;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T extends Recipe<?>> Collection<RecipeHolder<T>> byType(RecipeType<T> type) {
        return (Collection<RecipeHolder<T>>) (Collection) CLIENT_RECIPES.byType((RecipeType) type);
    }
}
