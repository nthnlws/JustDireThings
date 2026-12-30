package com.direwolf20.justdirethings.common.events;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.items.PolymorphicWand;
import com.direwolf20.justdirethings.common.items.PolymorphicWandV2;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;

public class PlayerEvents {
    public static final AttributeModifier stepHeight = new AttributeModifier(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "justdirestepassist"), 1.0, AttributeModifier.Operation.ADD_VALUE);
    public static final AttributeModifier creativeFlight = new AttributeModifier(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "justdireflight"), 1.0, AttributeModifier.Operation.ADD_VALUE);
    public static final AttributeModifier phase = new AttributeModifier(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "justdirephase"), 1.0, AttributeModifier.Operation.ADD_VALUE);

    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            ItemStack itemStack = player.getItemInHand(hand);
            if (itemStack.getItem() instanceof PolymorphicWand || itemStack.getItem() instanceof PolymorphicWandV2) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        });
    }

    public static void onPlayerDestroyItem(Player player, ItemStack itemStack, InteractionHand hand) {
        if (itemStack.getItem() instanceof ToggleableTool toggleableTool) {
            EnumSet<Ability> abilities = toggleableTool.getAbilities();
            for (Ability ability : abilities) {
                if (ToggleableTool.hasUpgrade(itemStack, ability) && ability.requiresUpgrade() && itemStack.getMaxDamage() - itemStack.getDamageValue() <= 1) {
                    ItemStack upgradeStack = new ItemStack(ability.getUpgradeItem().get());
                    player.drop(upgradeStack, true, net.minecraft.util.Prediction.PREDICTED);
                }
            }
        }
    }
}
