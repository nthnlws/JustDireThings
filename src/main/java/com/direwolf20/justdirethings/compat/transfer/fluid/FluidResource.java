package com.direwolf20.justdirethings.compat.transfer.fluid;

import com.direwolf20.justdirethings.compat.fluids.FluidStack;
import com.direwolf20.justdirethings.compat.fluids.FluidType;
import com.direwolf20.justdirethings.compat.fluids.FluidTypes;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

public final class FluidResource {
    public static final FluidResource EMPTY = new FluidResource(FluidVariant.blank());

    private final FluidVariant variant;

    private FluidResource(FluidVariant variant) {
        this.variant = variant == null ? FluidVariant.blank() : variant;
    }

    public static FluidResource of(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) return EMPTY;
        return new FluidResource(FluidVariant.of(fluid));
    }

    public static FluidResource of(FluidStack stack) {
        if (stack == null || stack.isEmpty()) return EMPTY;
        return new FluidResource(FluidVariant.of(stack.getFluid(), stack.getComponentsPatch()));
    }

    public static FluidResource of(FluidVariant variant) {
        if (variant == null || variant.isBlank()) return EMPTY;
        return new FluidResource(variant);
    }

    public FluidVariant toVariant() {
        return variant;
    }

    public boolean isEmpty() {
        return variant.isBlank();
    }

    public Fluid getFluid() {
        return variant.getFluid();
    }

    public FluidType getFluidType() {
        return FluidTypes.get(getFluid());
    }

    public boolean is(Fluid fluid) {
        return !isEmpty() && variant.isOf(fluid);
    }

    public boolean is(FluidType type) {
        return !isEmpty() && getFluidType() == type;
    }

    public boolean is(TagKey<Fluid> tag) {
        return !isEmpty() && getFluid().builtInRegistryHolder().is(tag);
    }

    public boolean is(Holder<Fluid> holder) {
        return !isEmpty() && getFluid().builtInRegistryHolder().equals(holder);
    }

    public FluidStack toStack(int amount) {
        if (isEmpty() || amount <= 0) return FluidStack.EMPTY;
        return new FluidStack(getFluid(), amount, variant.getComponentsPatch());
    }

    public DataComponentPatch getComponentsPatch() {
        return variant.getComponentsPatch();
    }

    public net.minecraft.core.component.DataComponentMap getComponents() {
        return variant.getComponents();
    }

    public <T> T get(DataComponentType<? extends T> type) {
        return isEmpty() ? null : toStack(1).get(type);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FluidResource that)) return false;
        return Objects.equals(variant, that.variant);
    }

    @Override
    public int hashCode() {
        return variant.hashCode();
    }

    @Override
    public String toString() {
        return isEmpty() ? "FluidResource[EMPTY]" : "FluidResource[" + BuiltInRegistries.FLUID.getKey(getFluid()) + "]";
    }
}
