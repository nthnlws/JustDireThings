package com.direwolf20.justdirethings.common.network.data;

import com.direwolf20.justdirethings.JustDireThings;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

/** Burn times resolved on the server, so that clients of a dedicated server can show them. */
public record FuelSyncPayload(Map<Item, Integer> burnTimes) implements CustomPacketPayload {
    public static final Type<FuelSyncPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(JustDireThings.MODID, "fuel_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FuelSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.registry(Registries.ITEM), ByteBufCodecs.VAR_INT),
            FuelSyncPayload::burnTimes,
            FuelSyncPayload::new);

    @Override
    public Type<FuelSyncPayload> type() {
        return TYPE;
    }
}
