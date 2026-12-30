package com.direwolf20.justdirethings.client.events;

import com.direwolf20.justdirethings.common.items.PortalGun;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.LeftClickableTool;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.common.network.data.LeftClickPayload;
import com.direwolf20.justdirethings.common.network.data.PortalGunLeftClickPayload;
import com.direwolf20.justdirethings.compat.network.ClientPacketDistributor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class PlayerEvents {
    public static void register() {
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            Player player = mc.player;
            if (player == null || !player.level().isClientSide()) return;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = player.getItemBySlot(slot);
                if (stack.getItem() instanceof ToggleableTool toggleableTool && !toggleableTool.getPassiveTickAbilities(stack).isEmpty()) {
                    toggleableTool.armorTick(player.level(), player, stack);
                }
            }
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            ItemStack itemStack = player.getItemInHand(hand);
            if (itemStack.getItem() instanceof ToggleableTool toggleableTool && itemStack.getItem() instanceof LeftClickableTool) {
                activateAbilities(itemStack, toggleableTool, player, hand, false, pos, direction);
            }
            if (world.isClientSide() && itemStack.getItem() instanceof PortalGun) {
                ClientPacketDistributor.sendToServer(new PortalGunLeftClickPayload());
            }
            return InteractionResult.PASS;
        });
    }

    public static int generatePosHash(BlockPos blockPos) {
        return (31 * 31 * blockPos.getX()) + (31 * 31 * blockPos.getY()) + blockPos.getZ();
    }

    public static void sendDestroyBlockProgress(int pBreakerId, BlockPos pPos, int pProgress, ServerPlayer serverPlayer) {
        serverPlayer.connection.send(new ClientboundBlockDestructionPacket(pBreakerId, pPos, pProgress));
    }

    private static void activateAbilities(ItemStack itemStack, ToggleableTool toggleableTool, Player player, InteractionHand hand, boolean air, BlockPos blockPos, Direction direction) {
        Set<Ability> abilities = LeftClickableTool.getLeftClickList(itemStack);
        if (!abilities.isEmpty()) {
            if (air) {
                toggleableTool.useAbility(player.level(), player, hand, false);
                ClientPacketDistributor.sendToServer(new LeftClickPayload(0, hand == InteractionHand.MAIN_HAND, BlockPos.ZERO, -1, -1, -1, false));
            } else {
                UseOnContext useoncontext = new UseOnContext(player.level(), player, hand, itemStack, new BlockHitResult(Vec3.atCenterOf(blockPos), direction, blockPos, false));
                toggleableTool.useOnAbility(useoncontext, false);
            }
        }
    }
}
