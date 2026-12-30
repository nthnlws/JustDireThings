package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.compat.common.ItemHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

/** Lets powered items pay durability damage with energy. */
@Mixin(ItemStack.class)
public abstract class ItemStackDamageMixin {
    @ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int justdirethings$damageItem(int amount, int originalAmount, ServerLevel level, ServerPlayer player, Consumer<ItemStack> onBreak) {
        ItemStack stack = (ItemStack) (Object) this;
        if (amount > 0 && stack.getItem() instanceof ItemHooks hooks && (player == null || !player.hasInfiniteMaterials()))
            return hooks.damageItem(stack, amount, player, item -> {});
        return amount;
    }
}
