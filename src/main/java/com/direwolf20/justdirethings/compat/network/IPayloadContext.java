package com.direwolf20.justdirethings.compat.network;

import net.minecraft.world.entity.player.Player;

public interface IPayloadContext {
    Player player();

    void enqueueWork(Runnable task);

    static IPayloadContext ofServer(net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.Context ctx) {
        return new IPayloadContext() {
            @Override
            public Player player() {
                return ctx.player();
            }

            @Override
            public void enqueueWork(Runnable task) {
                ctx.server().execute(task);
            }
        };
    }

    static IPayloadContext ofClient(net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context ctx) {
        return new IPayloadContext() {
            @Override
            public Player player() {
                return ctx.player();
            }

            @Override
            public void enqueueWork(Runnable task) {
                ctx.client().execute(task);
            }
        };
    }
}
