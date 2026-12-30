package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.client.itemcustomrenders.FluidbarDecorator;
import com.direwolf20.justdirethings.common.items.interfaces.FluidContainingItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the fluid bar on fluid containing items. */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
    @Inject(method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    private void justdirethings$fluidBar(Font font, ItemStack stack, int x, int y, String countText, CallbackInfo ci) {
        if (stack.getItem() instanceof FluidContainingItem)
            new FluidbarDecorator().render((GuiGraphicsExtractor) (Object) this, font, stack, x, y);
    }
}
