package com.direwolf20.justdirethings.common.network;

import java.util.Map;
import com.direwolf20.justdirethings.compat.common.FuelHelper;
import com.direwolf20.justdirethings.common.network.data.*;
import com.direwolf20.justdirethings.common.network.handler.*;
import com.direwolf20.justdirethings.compat.network.IPayloadContext;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.BiConsumer;

public class PacketHandler {
    private static <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, IPayloadContext> handler) {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, ctx) ->
                handler.accept(payload, IPayloadContext.ofServer(ctx)));
    }

    private static <T extends CustomPacketPayload> void registerClientboundType(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.clientboundPlay().register(type, codec);
    }

    private static <T extends CustomPacketPayload> void registerClientboundHandler(
            CustomPacketPayload.Type<T> type,
            BiConsumer<T, IPayloadContext> handler) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, ctx) ->
                handler.accept(payload, IPayloadContext.ofClient(ctx)));
    }

    public static void registerNetworking() {
        registerClientboundType(FuelSyncPayload.TYPE, FuelSyncPayload.STREAM_CODEC);
        // Going to Server
        registerServerbound(AreaAffectingPayload.TYPE, AreaAffectingPayload.STREAM_CODEC, AreaAffectingPacket.get()::handle);
        registerServerbound(BlockStateFilterPayload.TYPE, BlockStateFilterPayload.STREAM_CODEC, BlockStateFilterPacket.get()::handle);
        registerServerbound(BreakerPayload.TYPE, BreakerPayload.STREAM_CODEC, BreakerPacket.get()::handle);
        registerServerbound(ClickerPayload.TYPE, ClickerPayload.STREAM_CODEC, ClickerPacket.get()::handle);
        registerServerbound(CopyMachineSettingsPayload.TYPE, CopyMachineSettingsPayload.STREAM_CODEC, CopyMachineSettingsPacket.get()::handle);
        registerServerbound(DirectionSettingPayload.TYPE, DirectionSettingPayload.STREAM_CODEC, DirectionSettingPacket.get()::handle);
        registerServerbound(DropperSettingPayload.TYPE, DropperSettingPayload.STREAM_CODEC, DropperSettingPacket.get()::handle);
        registerServerbound(EnergyTransmitterSettingPayload.TYPE, EnergyTransmitterSettingPayload.STREAM_CODEC, EnergyTransmitterPacket.get()::handle);
        registerServerbound(FilterSettingPayload.TYPE, FilterSettingPayload.STREAM_CODEC, FilterSettingPacket.get()::handle);
        registerServerbound(GhostSlotPayload.TYPE, GhostSlotPayload.STREAM_CODEC, GhostSlotPacket.get()::handle);
        registerServerbound(LeftClickPayload.TYPE, LeftClickPayload.STREAM_CODEC, LeftClickPacket.get()::handle);
        registerServerbound(PlayerAccessorPayload.TYPE, PlayerAccessorPayload.STREAM_CODEC, PlayerAccessorPacket.get()::handle);
        registerServerbound(PortalGunFavoritePayload.TYPE, PortalGunFavoritePayload.STREAM_CODEC, PortalGunFavoritePacket.get()::handle);
        registerServerbound(PortalGunFavoriteChangePayload.TYPE, PortalGunFavoriteChangePayload.STREAM_CODEC, PortalGunFavoriteChangePacket.get()::handle);
        registerServerbound(PortalGunLeftClickPayload.TYPE, PortalGunLeftClickPayload.STREAM_CODEC, PortalGunLeftClickPacket.get()::handle);
        registerServerbound(RedstoneSettingPayload.TYPE, RedstoneSettingPayload.STREAM_CODEC, RedstoneSettingPacket.get()::handle);
        registerServerbound(SensorPayload.TYPE, SensorPayload.STREAM_CODEC, SensorPacket.get()::handle);
        registerServerbound(SwapperPayload.TYPE, SwapperPayload.STREAM_CODEC, SwapperPacket.get()::handle);
        registerServerbound(TickSpeedPayload.TYPE, TickSpeedPayload.STREAM_CODEC, TickSpeedPacket.get()::handle);
        registerServerbound(ToggleToolLeftRightClickPayload.TYPE, ToggleToolLeftRightClickPayload.STREAM_CODEC, ToggleToolLeftRightClickPacket.get()::handle);
        registerServerbound(ToggleToolPayload.TYPE, ToggleToolPayload.STREAM_CODEC, ToggleToolPacket.get()::handle);
        registerServerbound(ToggleToolSlotPayload.TYPE, ToggleToolSlotPayload.STREAM_CODEC, ToggleToolSlotPacket.get()::handle);
        registerServerbound(ToggleToolRefreshSlots.TYPE, ToggleToolRefreshSlots.STREAM_CODEC, ToggleToolRefreshSlotsPacket.get()::handle);
        registerServerbound(ParadoxMachineSnapshotPayload.TYPE, ParadoxMachineSnapshotPayload.STREAM_CODEC, ParadoxSnapshotPacket.get()::handle);
        registerServerbound(ParadoxRenderPayload.TYPE, ParadoxRenderPayload.STREAM_CODEC, ParadoxRenderPacket.get()::handle);
        registerServerbound(InventoryHolderSaveSlotPayload.TYPE, InventoryHolderSaveSlotPayload.STREAM_CODEC, InventoryHolderSaveSlotPacket.get()::handle);
        registerServerbound(InventoryHolderSettingsPayload.TYPE, InventoryHolderSettingsPayload.STREAM_CODEC, InventoryHolderSettingsPacket.get()::handle);
        registerServerbound(InventoryHolderMoveItemsPayload.TYPE, InventoryHolderMoveItemsPayload.STREAM_CODEC, InventoryHolderMoveItemsPacket.get()::handle);
        registerServerbound(ExperienceHolderPayload.TYPE, ExperienceHolderPayload.STREAM_CODEC, ExperienceHolderPacket.get()::handle);
        registerServerbound(ExperienceHolderSettingsPayload.TYPE, ExperienceHolderSettingsPayload.STREAM_CODEC, ExperienceHolderSettingsPacket.get()::handle);
        registerServerbound(ToolSettingsGUIPayload.TYPE, ToolSettingsGUIPayload.STREAM_CODEC, ToolSettingsGUIPacket.get()::handle);
        registerServerbound(ItemCollectorSettingsPayload.TYPE, ItemCollectorSettingsPayload.STREAM_CODEC, ItemCollectorSettingsPacket.get()::handle);

        // Going to Client (types registered on both sides)
        registerClientboundType(ClientSoundPayload.TYPE, ClientSoundPayload.STREAM_CODEC);
        registerClientboundType(ParadoxSyncPayload.TYPE, ParadoxSyncPayload.STREAM_CODEC);
    }

    public static void registerClientNetworking() {
        registerClientboundHandler(FuelSyncPayload.TYPE, (payload, context) -> FuelHelper.syncedBurnTimes = Map.copyOf(payload.burnTimes()));
        registerClientboundHandler(ClientSoundPayload.TYPE, ClientSoundPacket.get()::handle);
        registerClientboundHandler(ParadoxSyncPayload.TYPE, ParadoxSyncPacket.get()::handle);
    }
}
