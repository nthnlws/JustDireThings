package com.direwolf20.justdirethings.compat.common;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.resources.Identifier;

public class TicketController {
    private final Identifier id;

    public TicketController(Identifier id, Object callback) {
        this.id = id;
    }

    public Identifier id() {
        return id;
    }

    public boolean forceChunk(ServerLevel level, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        return level.setChunkForced(chunkX, chunkZ, add);
    }

    public boolean forceChunk(ServerLevel level, net.minecraft.world.entity.Entity owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        return level.setChunkForced(chunkX, chunkZ, add);
    }

    public boolean forceChunk(ServerLevel level, ChunkPos pos, boolean add) {
        return level.setChunkForced(pos.x(), pos.z(), add);
    }
}
