package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.common.items.FuelCanister;
import com.direwolf20.justdirethings.compat.common.FuelHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The fuel canister's burn time depends on how much fuel it holds, so it cannot be a fixed component. */
@Mixin(AbstractFurnaceBlockEntity.class)
public class FurnaceFuelDurationMixin {

    @Inject(method = "getBurnDuration", at = @At("HEAD"), cancellable = true)
    private void justdirethings$fuelCanisterBurnTime(ServerLevel level, ItemStack fuel, CallbackInfoReturnable<Integer> cir) {
        if (fuel.getItem() instanceof FuelCanister) {
            cir.setReturnValue(FuelHelper.canisterBurnTime(fuel));
        }
    }
}
