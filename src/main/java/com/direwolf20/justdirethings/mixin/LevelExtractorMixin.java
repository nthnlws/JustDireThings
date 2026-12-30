package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.client.events.RenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Screen overlays: none while phasing through blocks, and the underwater one inside the mod's fluids. */
@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Inject(method = "getViewBlockingState", at = @At("HEAD"), cancellable = true)
    private static void justdirethings$noBlockOverlayWhilePhasing(LocalPlayer player, Frustum frustum, CallbackInfoReturnable<BlockState> cir) {
        if (RenderEvents.shouldSuppressBlockOverlay(player))
            cir.setReturnValue(null);
    }

    @Inject(method = "extractPlayerState", at = @At("TAIL"))
    private void justdirethings$fluidOverlay(Camera camera, DeltaTracker deltaTracker, float partialTicks, PlayerRenderState state, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || state.waterOverlay != null || !mc.options.getCameraType().isFirstPerson())
            return;
        BlockPos eyePos = BlockPos.containing(player.getEyePosition());
        FluidState fluid = player.level().getFluidState(eyePos);
        if (fluid.isEmpty() || !BuiltInRegistries.FLUID.getKey(fluid.getType()).getNamespace().equals(JustDireThings.MODID)
                || player.getEyeY() >= eyePos.getY() + fluid.getHeight(player.level(), eyePos))
            return;
        float brightness = Lightmap.getBrightness(player.level().dimensionType(), player.level().getMaxLocalRawBrightness(eyePos));
        state.waterOverlay = new PlayerRenderState.WaterOverlay(
                ARGB.colorFromFloat(0.1F, brightness, brightness, brightness), -player.getYRot() / 64.0F, player.getXRot() / 64.0F);
    }
}
