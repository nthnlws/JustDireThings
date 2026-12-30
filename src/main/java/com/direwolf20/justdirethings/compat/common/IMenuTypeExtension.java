package com.direwolf20.justdirethings.compat.common;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class IMenuTypeExtension {
    private IMenuTypeExtension() {
    }

    public interface IContainerFactory<T extends AbstractContainerMenu> {
        T create(int windowId, Inventory inv, RegistryFriendlyByteBuf data);
    }

    public static <T extends AbstractContainerMenu> MenuType<T> create(IContainerFactory<T> factory) {
        StreamCodec<RegistryFriendlyByteBuf, byte[]> rawBytes = StreamCodec.of(
                (buf, bytes) -> {
                    buf.writeVarInt(bytes.length);
                    buf.writeBytes(bytes);
                },
                buf -> {
                    int len = buf.readVarInt();
                    byte[] bytes = new byte[len];
                    buf.readBytes(bytes);
                    return bytes;
                }
        );
        return new ExtendedMenuType<>((syncId, inv, bytes) -> {
            io.netty.buffer.ByteBuf raw = io.netty.buffer.Unpooled.wrappedBuffer(bytes);
            RegistryFriendlyByteBuf friendly = new RegistryFriendlyByteBuf(raw, inv.player.registryAccess());
            return factory.create(syncId, inv, friendly);
        }, rawBytes);
    }
}
