package com.direwolf20.justdirethings.common.events;

import com.direwolf20.justdirethings.common.network.data.FuelSyncPayload;
import com.direwolf20.justdirethings.compat.common.FuelHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class FuelSync {
    private FuelSync() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler, FuelSyncPayload.TYPE))
                sender.sendPacket(payload(server));
        });
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            FuelSyncPayload payload = payload(server);
            server.getPlayerList().getPlayers().forEach(player -> {
                if (ServerPlayNetworking.canSend(player, FuelSyncPayload.TYPE))
                    ServerPlayNetworking.send(player, payload);
            });
        });
    }

    public static FuelSyncPayload payload(MinecraftServer server) {
        Map<Item, Integer> burnTimes = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (!stack.has(DataComponents.COOKING_FUEL)) continue;
            int burnTime = FuelHelper.burnTime(server.overworld(), stack);
            if (burnTime > 0) burnTimes.put(item, burnTime);
        }
        return new FuelSyncPayload(burnTimes);
    }
}
