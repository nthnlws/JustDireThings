package com.direwolf20.justdirethings.compat.fluids;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;

import java.util.Objects;

public final class SimpleFluidContent {
    public static final SimpleFluidContent EMPTY = new SimpleFluidContent(FluidStack.EMPTY);

    public static final Codec<SimpleFluidContent> CODEC = FluidStack.OPTIONAL_CODEC.xmap(
            SimpleFluidContent::copyOf,
            SimpleFluidContent::copy
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SimpleFluidContent> STREAM_CODEC = FluidStack.OPTIONAL_STREAM_CODEC.map(
            SimpleFluidContent::copyOf,
            SimpleFluidContent::copy
    );

    private final FluidStack stack;

    private SimpleFluidContent(FluidStack stack) {
        this.stack = stack == null || stack.isEmpty() ? FluidStack.EMPTY : stack.copy();
    }

    public static SimpleFluidContent copyOf(FluidStack stack) {
        if (stack == null || stack.isEmpty()) return EMPTY;
        return new SimpleFluidContent(stack);
    }

    public FluidStack copy() {
        return stack.copy();
    }

    public Fluid getFluid() {
        return stack.getFluid();
    }

    public int getAmount() {
        return stack.getAmount();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SimpleFluidContent that)) return false;
        return Objects.equals(stack, that.stack);
    }

    @Override
    public int hashCode() {
        return stack.hashCode();
    }
}
