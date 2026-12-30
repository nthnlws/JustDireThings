package com.direwolf20.justdirethings.compat.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockSnapshot {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;

    private BlockSnapshot(Level level, BlockPos pos, BlockState state) {
        this.level = level;
        this.pos = pos.immutable();
        this.state = state;
    }

    public static BlockSnapshot create(net.minecraft.resources.ResourceKey<Level> dimension, Level level, BlockPos pos) {
        return new BlockSnapshot(level, pos, level.getBlockState(pos));
    }

    public Level getLevel() { return level; }
    public BlockPos getPos() { return pos; }
    public BlockState getState() { return state; }
}
