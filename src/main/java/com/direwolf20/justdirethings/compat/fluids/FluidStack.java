package com.direwolf20.justdirethings.compat.fluids;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

public class FluidStack {
    public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0, DataComponentPatch.EMPTY);

    public static final Codec<FluidStack> OPTIONAL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("id").forGetter(FluidStack::getFluid),
            Codec.INT.optionalFieldOf("amount", 0).forGetter(FluidStack::getAmount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
    ).apply(instance, FluidStack::new));

    public static final Codec<FluidStack> CODEC = OPTIONAL_CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.FLUID), FluidStack::getFluid,
            ByteBufCodecs.VAR_INT, FluidStack::getAmount,
            DataComponentPatch.STREAM_CODEC, FluidStack::getComponentsPatch,
            FluidStack::new
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = OPTIONAL_STREAM_CODEC;

    private final Fluid fluid;
    private int amount;
    private DataComponentPatch components;

    public FluidStack(Fluid fluid, int amount) {
        this(fluid, amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Fluid fluid, int amount, DataComponentPatch components) {
        this.fluid = fluid == null ? Fluids.EMPTY : fluid;
        this.amount = Math.max(0, amount);
        this.components = components == null ? DataComponentPatch.EMPTY : components;
    }

    public Fluid getFluid() {
        return fluid;
    }

    public int getAmount() {
        return isEmpty() ? 0 : amount;
    }

    public void setAmount(int amount) {
        this.amount = Math.max(0, amount);
    }

    public void grow(int delta) {
        setAmount(this.amount + delta);
    }

    public void shrink(int delta) {
        setAmount(this.amount - delta);
    }

    public boolean isEmpty() {
        return fluid == Fluids.EMPTY || amount <= 0;
    }

    public boolean is(Fluid other) {
        return fluid == other;
    }

    public boolean is(TagKey<Fluid> tag) {
        return fluid.builtInRegistryHolder().is(tag);
    }

    public boolean is(FluidType type) {
        return getFluidType() == type;
    }

    public FluidType getFluidType() {
        return FluidTypes.get(fluid);
    }

    public DataComponentPatch getComponentsPatch() {
        return components;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(net.minecraft.core.component.DataComponentType<? extends T> type) {
        return components.get(net.minecraft.core.component.DataComponentMap.EMPTY, (net.minecraft.core.component.DataComponentType<T>) type);
    }

    public FluidStack copy() {
        return isEmpty() ? EMPTY : new FluidStack(fluid, amount, components);
    }

    public FluidStack copyWithAmount(int amount) {
        if (fluid == Fluids.EMPTY || amount <= 0) return EMPTY;
        return new FluidStack(fluid, amount, components);
    }

    public Component getHoverName() {
        return getFluidType().getDescription(this);
    }

    public static boolean isSameFluidSameComponents(FluidStack a, FluidStack b) {
        if (a.isEmpty() && b.isEmpty()) return true;
        return a.fluid == b.fluid && Objects.equals(a.components, b.components);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FluidStack that)) return false;
        if (isEmpty() && that.isEmpty()) return true;
        return amount == that.amount && fluid == that.fluid && Objects.equals(components, that.components);
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 0 : Objects.hash(fluid, amount, components);
    }
}
