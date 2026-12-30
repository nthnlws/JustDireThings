package com.direwolf20.justdirethings.compat.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class ToolModifiedStateHelper {
    private static final Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> STRIPPABLES = Map.ofEntries(
            Map.entry(Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_WOOD),
            Map.entry(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG),
            Map.entry(Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_WOOD),
            Map.entry(Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG),
            Map.entry(Blocks.PALE_OAK_WOOD, Blocks.STRIPPED_PALE_OAK_WOOD),
            Map.entry(Blocks.PALE_OAK_LOG, Blocks.STRIPPED_PALE_OAK_LOG),
            Map.entry(Blocks.ACACIA_WOOD, Blocks.STRIPPED_ACACIA_WOOD),
            Map.entry(Blocks.ACACIA_LOG, Blocks.STRIPPED_ACACIA_LOG),
            Map.entry(Blocks.CHERRY_WOOD, Blocks.STRIPPED_CHERRY_WOOD),
            Map.entry(Blocks.CHERRY_LOG, Blocks.STRIPPED_CHERRY_LOG),
            Map.entry(Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_WOOD),
            Map.entry(Blocks.BIRCH_LOG, Blocks.STRIPPED_BIRCH_LOG),
            Map.entry(Blocks.JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_WOOD),
            Map.entry(Blocks.JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_LOG),
            Map.entry(Blocks.SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_WOOD),
            Map.entry(Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG),
            Map.entry(Blocks.MANGROVE_WOOD, Blocks.STRIPPED_MANGROVE_WOOD),
            Map.entry(Blocks.MANGROVE_LOG, Blocks.STRIPPED_MANGROVE_LOG),
            Map.entry(Blocks.WARPED_STEM, Blocks.STRIPPED_WARPED_STEM),
            Map.entry(Blocks.WARPED_HYPHAE, Blocks.STRIPPED_WARPED_HYPHAE),
            Map.entry(Blocks.CRIMSON_STEM, Blocks.STRIPPED_CRIMSON_STEM),
            Map.entry(Blocks.CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_HYPHAE),
            Map.entry(Blocks.BAMBOO_BLOCK, Blocks.STRIPPED_BAMBOO_BLOCK)
    );

    private ToolModifiedStateHelper() {
    }

    @Nullable
    public static BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        if (ability.equals(ItemAbilities.HOE_TILL)) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            if (level.getBlockState(pos.above()).isAir()) {
                if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH) || state.is(Blocks.DIRT)) {
                    return Blocks.FARMLAND.defaultBlockState();
                }
                if (state.is(Blocks.COARSE_DIRT)) {
                    return Blocks.DIRT.defaultBlockState();
                }
            }
            return null;
        }
        if (ability.equals(ItemAbilities.SHOVEL_FLATTEN)) {
            if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.PODZOL) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.MYCELIUM) || state.is(Blocks.ROOTED_DIRT)) {
                return Blocks.DIRT_PATH.defaultBlockState();
            }
            return null;
        }
        if (ability.equals(ItemAbilities.SHOVEL_DOUSE)) {
            if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
                return state.setValue(CampfireBlock.LIT, false);
            }
            return null;
        }
        if (ability.equals(ItemAbilities.AXE_STRIP)) {
            var stripped = STRIPPABLES.get(state.getBlock());
            if (stripped != null) {
                BlockState result = stripped.defaultBlockState();
                if (state.hasProperty(BlockStateProperties.AXIS) && result.hasProperty(BlockStateProperties.AXIS)) {
                    result = result.setValue(BlockStateProperties.AXIS, state.getValue(BlockStateProperties.AXIS));
                }
                return result;
            }
            return null;
        }
        if (ability.equals(ItemAbilities.AXE_SCRAPE)) {
            return WeatheringCopper.getPrevious(state).orElse(null);
        }
        if (ability.equals(ItemAbilities.AXE_WAX_OFF)) {
            return HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock()) != null
                    ? HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock()).withPropertiesOf(state)
                    : null;
        }
        return null;
    }
}
