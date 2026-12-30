package com.direwolf20.justdirethings.common.events;

import com.direwolf20.justdirethings.common.items.interfaces.AbilityMethods;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class BlockEvents {
    public static boolean alreadyBreaking = false;
    public static BlockPos spawnDropsAtPos = BlockPos.ZERO;

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (level.isClientSide()) return true;
            ItemStack itemStack = player.getMainHandItem();
            if (!alreadyBreaking && itemStack.getItem() instanceof ToggleableTool toggleableTool && itemStack.isCorrectToolForDrops(state)) {
                alreadyBreaking = true;
                try {
                    toggleableTool.mineBlocksAbility(itemStack, player.level(), pos, player);
                } finally {
                    alreadyBreaking = false;
                    spawnDropsAtPos = BlockPos.ZERO;
                }
                return false;
            }
            return true;
        });
    }

    public static boolean handleBlockDrops(ItemStack tool, Player player, ServerLevel serverLevel, BlockPos breakPos, BlockState state, BlockEntity be, List<ItemStack> drops, int xp) {
        if (alreadyBreaking && tool.getItem() instanceof ToggleableTool) {
            BlockPos spawnAt = spawnDropsAtPos == null || spawnDropsAtPos.equals(BlockPos.ZERO) ? player.blockPosition() : spawnDropsAtPos;
            AbilityMethods.handleDrops(tool, serverLevel, spawnAt, player, breakPos, drops, state, xp);
            state.spawnAfterBreak(serverLevel, breakPos, tool, false, player);
            return true;
        }
        return false;
    }
}
