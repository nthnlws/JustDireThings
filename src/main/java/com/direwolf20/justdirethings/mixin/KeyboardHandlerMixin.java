package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.client.events.EventKeyInput;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Custom key bindings for tool abilities. */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void justdirethings$onKeyPress(long handle, int action, KeyEvent event, CallbackInfo ci) {
        if (action == InputConstants.PRESS && handle == Minecraft.getInstance().getWindow().handle())
            EventKeyInput.onKeyPress(event.key());
    }
}
