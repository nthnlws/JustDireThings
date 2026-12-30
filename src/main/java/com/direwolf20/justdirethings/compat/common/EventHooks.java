package com.direwolf20.justdirethings.compat.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class EventHooks {
    private EventHooks() {
    }

    public static float getBreakSpeed(Player player, BlockState state, float originalSpeed, BlockPos pos) {
        return originalSpeed;
    }

    public static boolean onProjectileImpact(Projectile projectile, HitResult hitResult) {
        return false;
    }

    public static void onPlayerDestroyItem(Player player, ItemStack stack, InteractionHand hand) {
        com.direwolf20.justdirethings.common.events.PlayerEvents.onPlayerDestroyItem(player, stack, hand);
    }

    public static boolean onBlockPlace(Entity entity, BlockSnapshot snapshot, Direction direction) {
        return false;
    }

    public static void finalizeMobSpawn(Mob mob, ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable Object spawnData) {
        mob.finalizeSpawn(level, difficulty, reason, null);
    }
}
