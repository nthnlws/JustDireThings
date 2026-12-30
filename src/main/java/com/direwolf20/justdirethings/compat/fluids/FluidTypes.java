package com.direwolf20.justdirethings.compat.fluids;

import net.minecraft.world.level.material.Fluid;

import java.util.IdentityHashMap;
import java.util.Map;

public final class FluidTypes {
    private static final Map<Fluid, FluidType> BY_FLUID = new IdentityHashMap<>();

    private FluidTypes() {
    }

    public static void register(Fluid fluid, FluidType type) {
        BY_FLUID.put(fluid, type);
    }

    public static FluidType get(Fluid fluid) {
        FluidType registered = BY_FLUID.get(fluid);
        return registered != null ? registered : FluidType.forFluid(fluid);
    }
}
