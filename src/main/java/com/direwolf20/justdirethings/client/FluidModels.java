package com.direwolf20.justdirethings.client;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.compat.client.FluidModelHelper;
import com.direwolf20.justdirethings.setup.JDTRegistration;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import java.awt.*;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public final class FluidModels {
    private static final Material STILL = new Material(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "block/fluid_source"));
    private static final Material FLOW = new Material(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "block/fluid_flowing"));
    private static final Material OVERLAY = new Material(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "block/fluid_overlay"));
    private static final Material STILL_POLYMORPHIC = new Material(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "block/fluid_source_polymorphic"));
    private static final Material FLOW_POLYMORPHIC = new Material(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "block/fluid_flowing_polymorphic"));

    public static final float HUE_SPEED = 4.0f / 1000.0f;

    private FluidModels() {
    }

    public static void register() {
        registerPair(JDTRegistration.POLYMORPHIC_FLUID_SOURCE, JDTRegistration.POLYMORPHIC_FLUID_FLOWING, STILL_POLYMORPHIC, FLOW_POLYMORPHIC, () -> currentRainbowArgb(0f));
        registerPair(JDTRegistration.PORTAL_FLUID_SOURCE, JDTRegistration.PORTAL_FLUID_FLOWING, STILL, FLOW, () -> 0xFF00DD00);
        registerPair(JDTRegistration.UNSTABLE_PORTAL_FLUID_SOURCE, JDTRegistration.UNSTABLE_PORTAL_FLUID_FLOWING, STILL, FLOW, () -> 0xFF9400D3);
        registerPair(JDTRegistration.TIME_FLUID_SOURCE, JDTRegistration.TIME_FLUID_FLOWING, STILL, FLOW, () -> 0x7700FF00);
        registerPair(JDTRegistration.XP_FLUID_SOURCE, JDTRegistration.XP_FLUID_FLOWING, STILL, FLOW, () -> 0xFF32CD32);
        registerPair(JDTRegistration.UNREFINED_T2_FLUID_SOURCE, JDTRegistration.UNREFINED_T2_FLUID_FLOWING, STILL, FLOW, () -> 0xFF8B4500);
        registerPair(JDTRegistration.REFINED_T2_FLUID_SOURCE, JDTRegistration.REFINED_T2_FLUID_FLOWING, STILL, FLOW, () -> 0xFF8B0000);
        registerPair(JDTRegistration.UNREFINED_T3_FLUID_SOURCE, JDTRegistration.UNREFINED_T3_FLUID_FLOWING, STILL, FLOW, () -> 0xFF64D5AD);
        registerPair(JDTRegistration.REFINED_T3_FLUID_SOURCE, JDTRegistration.REFINED_T3_FLUID_FLOWING, STILL, FLOW, () -> 0xFF40C7C7);
        registerPair(JDTRegistration.UNREFINED_T4_FLUID_SOURCE, JDTRegistration.UNREFINED_T4_FLUID_FLOWING, STILL, FLOW, () -> 0xFF36484A);
        registerPair(JDTRegistration.REFINED_T4_FLUID_SOURCE, JDTRegistration.REFINED_T4_FLUID_FLOWING, STILL, FLOW, () -> 0xFF1B2027);
    }

    private static void registerPair(Supplier<? extends Fluid> still, Supplier<? extends Fluid> flowing, Material stillMat, Material flowMat, IntSupplier colorSupplier) {
        BlockTintSource tint = new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return colorSupplier.getAsInt();
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return colorSupplier.getAsInt();
            }
        };
        FluidModel.Unbaked model = new FluidModel.Unbaked(stillMat, flowMat, OVERLAY, tint);
        FluidRenderingRegistry.register(still.get(), model);
        FluidRenderingRegistry.register(flowing.get(), model);
        FluidModelHelper.registerColor(still.get(), colorSupplier);
        FluidModelHelper.registerColor(flowing.get(), colorSupplier);
    }

    public static int currentRainbowArgb(float partialTicks) {
        var level = Minecraft.getInstance().level;
        float time = level != null ? level.getGameTime() + partialTicks : 0f;
        float hue = (time * HUE_SPEED) % 1.0f;
        if (hue < 0f) hue += 1.0f;
        int rgb = Color.HSBtoRGB(hue, 1.0f, 1.0f);
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }
}
