package com.direwolf20.justdirethings.client.events;

import com.direwolf20.justdirethings.client.KeyBindings;
import com.direwolf20.justdirethings.client.screens.AdvPortalRadialMenu;
import com.direwolf20.justdirethings.common.items.PortalGunV2;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.LeftClickableTool;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableItem;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.common.network.data.LeftClickPayload;
import com.direwolf20.justdirethings.common.network.data.ToggleToolPayload;
import com.direwolf20.justdirethings.common.network.data.ToolSettingsGUIPayload;
import com.direwolf20.justdirethings.compat.network.ClientPacketDistributor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

import static com.direwolf20.justdirethings.util.MiscTools.getHitResult;

public class EventKeyInput {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(EventKeyInput::handleEventInput);
    }

    public static void handleEventInput(Minecraft mc) {
        if (mc.player == null)
            return;

        if (KeyBindings.toolUI.consumeClick()) {
            ClientPacketDistributor.sendToServer(new ToolSettingsGUIPayload());
        }

        ItemStack portalGun = PortalGunV2.getPortalGunv2(mc.player);
        if (!portalGun.isEmpty()) {
            if (!(mc.gui.screen() instanceof AdvPortalRadialMenu) && KeyBindings.toggleTool.consumeClick()) {
                mc.gui.setScreen(new AdvPortalRadialMenu(portalGun));
            }
        }

        ItemStack toggleableItem = ToggleableItem.getToggleableItem(mc.player);
        if (!toggleableItem.isEmpty()) {
            if (KeyBindings.toggleTool.consumeClick()) {
                ClientPacketDistributor.sendToServer(new ToggleToolPayload("enabled"));
            }
        }
    }

    public static void onKeyPress(int key) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.gui.screen() != null)
            return;
        Player player = mc.player;
        int totalSize = mc.player.getInventory().getContainerSize();
        for (int i = 0; i < totalSize; i++) {
            ItemStack itemStack = mc.player.getInventory().getItem(i);
            if (itemStack.getItem() instanceof ToggleableTool toggleableTool && itemStack.getItem() instanceof LeftClickableTool) {
                activateAbilities(itemStack, key, toggleableTool, player, i, false);
            }
        }
    }

    public static void onMousePress(int button) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.gui.screen() != null || button == 0 || button == 1)
            return;
        Player player = mc.player;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack itemStack = mc.player.getInventory().getItem(i);
            if (itemStack.getItem() instanceof ToggleableTool toggleableTool && itemStack.getItem() instanceof LeftClickableTool) {
                activateAbilities(itemStack, button, toggleableTool, player, i, true);
            }
        }
    }

    private static void activateAbilities(ItemStack itemStack, int key, ToggleableTool toggleableTool, Player player, int invSlot, boolean isMouse) {
        List<Ability> abilities = LeftClickableTool.getCustomBindingListFor(itemStack, key, isMouse, player);
        if (!abilities.isEmpty()) {
            toggleableTool.useAbility(player.level(), player, itemStack, key, isMouse);
            BlockHitResult blockHitResult = getHitResult(player);
            if (blockHitResult.getType() == HitResult.Type.BLOCK) {
                UseOnContext useoncontext = new UseOnContext(player.level(), player, InteractionHand.MAIN_HAND, itemStack, blockHitResult);
                toggleableTool.useOnAbility(useoncontext, itemStack, key, isMouse);
            }
            ClientPacketDistributor.sendToServer(new LeftClickPayload(0, false, BlockPos.ZERO, -1, invSlot, key, isMouse));
        }
    }
}
