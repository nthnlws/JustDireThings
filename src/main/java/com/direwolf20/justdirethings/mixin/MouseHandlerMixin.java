package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.client.events.EventKeyInput;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Custom mouse bindings for tool abilities. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void justdirethings$onButton(long handle, MouseButtonInfo button, int action, CallbackInfo ci) {
        if (action == InputConstants.PRESS && handle == Minecraft.getInstance().getWindow().handle())
            EventKeyInput.onMousePress(button.button());
    }
}
