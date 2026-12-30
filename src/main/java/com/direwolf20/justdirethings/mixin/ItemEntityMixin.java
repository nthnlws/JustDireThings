package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.compat.common.ItemHooks;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dropped-item behaviour such as lava repair. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void justdirethings$onEntityItemUpdate(CallbackInfo ci) {
        ItemEntity entity = (ItemEntity) (Object) this;
        ItemStack stack = entity.getItem();
        if (stack.getItem() instanceof ItemHooks hooks && hooks.onEntityItemUpdate(stack, entity))
            ci.cancel();
    }
}
