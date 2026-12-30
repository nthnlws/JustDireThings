package com.direwolf20.justdirethings.compat.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

public class BlockCapabilityCache<T, C> {
    private final Capabilities.CapKey<T, C> capability;
    private final ServerLevel level;
    private final BlockPos pos;
    @Nullable
    private final C context;

    private BlockCapabilityCache(Capabilities.CapKey<T, C> capability, ServerLevel level, BlockPos pos, @Nullable C context) {
        this.capability = capability;
        this.level = level;
        this.pos = pos.immutable();
        this.context = context;
    }

    public static <T, C> BlockCapabilityCache<T, C> create(Capabilities.CapKey<T, C> capability, ServerLevel level, BlockPos pos, @Nullable C context) {
        return new BlockCapabilityCache<>(capability, level, pos, context);
    }

    public static <T, C> BlockCapabilityCache<T, C> create(Capabilities.CapKey<T, C> capability, ServerLevel level, BlockPos pos, @Nullable C context, java.util.function.BooleanSupplier isValid, Runnable invalidationListener) {
        return new BlockCapabilityCache<>(capability, level, pos, context);
    }

    @Nullable
    public T getCapability() {
        if (!level.isLoaded(pos)) return null;
        return Capabilities.getBlockCapability(capability, level, pos, null, null, context);
    }

    public BlockPos pos() {
        return pos;
    }

    public ServerLevel level() {
        return level;
    }
}
