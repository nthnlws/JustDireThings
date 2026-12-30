package com.direwolf20.justdirethings.compat.client;

public final class FluidTintSources {
    private FluidTintSources() {
    }

    public static FluidTintSource constant(int argb) {
        return state -> argb;
    }
}
