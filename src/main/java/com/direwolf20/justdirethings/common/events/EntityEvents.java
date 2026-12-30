package com.direwolf20.justdirethings.common.events;

import com.direwolf20.justdirethings.compat.fluids.FluidStack;
import com.direwolf20.justdirethings.compat.fluids.FluidType;
import com.direwolf20.justdirethings.datagen.recipes.FluidDropRecipe;
import com.direwolf20.justdirethings.setup.JDTRegistration;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class EntityEvents {
    public record FluidInputs(BlockState blockState, Item item) {
    }

    static Map<FluidInputs, BlockState> fluidCraftCache = new HashMap<>();

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> clearCache());
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> clearCache());
        ServerTickEvents.END_LEVEL_TICK.register(serverLevel -> {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof ItemEntity itemEntity && !itemEntity.isRemoved()) {
                    handleFluidDropCraft(itemEntity, serverLevel);
                }
            }
        });
    }

    public static void handleFluidDropCraft(ItemEntity itemEntity, Level level) {
        BlockState blockState = itemEntity.getInBlockState();
        if (!(blockState.getBlock() instanceof LiquidBlock)) return;
        BlockState fluidDropOutput = findRecipe(blockState, itemEntity);
        if (fluidDropOutput != null && !fluidDropOutput.isAir()) {
            BlockPos blockPos = itemEntity.blockPosition();
            if (level.setBlockAndUpdate(blockPos, fluidDropOutput)) {
                itemEntity.getItem().shrink(1);
                FluidStack fluidStack = new FluidStack(level.getFluidState(blockPos).getType(), 1000);
                FluidType fluidType = fluidStack.getFluidType();
                if (fluidType.isVaporizedOnPlacement(level, blockPos, fluidStack)) {
                    level.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());
                    fluidType.onVaporize(null, level, blockPos, fluidStack);
                } else {
                    if (!level.isClientSide())
                        level.playSound(null, blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
        }
    }

    @Nullable
    private static BlockState findRecipe(BlockState blockState, ItemEntity entity) {
        FluidInputs fluidInputs = new FluidInputs(blockState, entity.getItem().getItem());
        if (fluidCraftCache.containsKey(fluidInputs))
            return fluidCraftCache.get(fluidInputs);
        if (!(entity.level() instanceof ServerLevel serverLevel))
            return null;

        for (RecipeHolder<FluidDropRecipe> recipe : serverLevel.getServer().getRecipeManager().getAllOfType(JDTRegistration.FLUID_DROP_RECIPE_TYPE.get())) {
            FluidDropRecipe fluidDropRecipe = recipe.value();
            if (fluidDropRecipe.matches(blockState, entity.getItem())) {
                fluidCraftCache.put(fluidInputs, fluidDropRecipe.getOutput());
                break;
            }
        }
        if (!fluidCraftCache.containsKey(fluidInputs))
            fluidCraftCache.put(fluidInputs, Blocks.AIR.defaultBlockState());
        return fluidCraftCache.get(fluidInputs);
    }

    public static void clearCache() {
        fluidCraftCache.clear();
    }
}
