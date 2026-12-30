package com.direwolf20.justdirethings.compat.client;

import com.direwolf20.justdirethings.compat.fluids.FluidStack;
import net.minecraft.world.level.material.Fluid;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.IntSupplier;

public final class FluidModelHelper {
    private static final Map<Fluid, IntSupplier> FLUID_COLORS = new IdentityHashMap<>();

    private FluidModelHelper() {
    }

    public static void registerColor(Fluid fluid, IntSupplier colorSupplier) {
        FLUID_COLORS.put(fluid, colorSupplier);
    }

    public static int getFluidColor(Fluid fluid) {
        IntSupplier supplier = FLUID_COLORS.get(fluid);
        return supplier != null ? supplier.getAsInt() : 0xFFFFFFFF;
    }

    public static int getFluidColor(FluidStack stack) {
        return stack.isEmpty() ? 0xFFFFFFFF : getFluidColor(stack.getFluid());
    }
}
