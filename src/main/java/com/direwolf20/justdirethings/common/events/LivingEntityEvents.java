package com.direwolf20.justdirethings.common.events;

import com.direwolf20.justdirethings.common.items.TotemOfDeathRecall;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.AbilityParams;
import com.direwolf20.justdirethings.common.items.interfaces.Helpers;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.util.NBTHelpers;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class LivingEntityEvents {
    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(LivingEntityEvents::allowDamage);
        ServerLivingEntityEvents.ALLOW_DEATH.register(LivingEntityEvents::allowDeath);
        ServerPlayerEvents.COPY_FROM.register(LivingEntityEvents::onPlayerClone);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                syncArmorAbilities(player);
            }
        });
    }

    private static void syncArmorAbilities(ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof ToggleableTool toggleableTool) {
            if (toggleableTool.hasAbility(Ability.ELYTRA)) {
                boolean shouldGlide = toggleableTool.canUseAbilityAndDurability(chest, Ability.ELYTRA);
                boolean hasComponent = chest.has(DataComponents.GLIDER);
                if (shouldGlide && !hasComponent) {
                    chest.set(DataComponents.GLIDER, Unit.INSTANCE);
                } else if (!shouldGlide && hasComponent) {
                    chest.remove(DataComponents.GLIDER);
                }
            }
            if (toggleableTool.hasAbility(Ability.FLIGHT)) {
                boolean shouldFly = toggleableTool.canUseAbilityAndDurability(chest, Ability.FLIGHT);
                if (shouldFly && !player.getAbilities().mayfly) {
                    player.getAbilities().mayfly = true;
                    player.onUpdateAbilities();
                } else if (!shouldFly && player.getAbilities().mayfly && !player.isCreative() && !player.isSpectator()) {
                    player.getAbilities().mayfly = false;
                    player.getAbilities().flying = false;
                    player.onUpdateAbilities();
                }
            }
        }
    }

    private static boolean allowDamage(LivingEntity target, DamageSource source, float amount) {
        if (target instanceof Player player) {
            ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chestplate.getItem() instanceof ToggleableTool toggleableTool && toggleableTool.canUseAbilityAndDurability(chestplate, Ability.ELYTRA)) {
                if (source.is(DamageTypes.FLY_INTO_WALL)) {
                    Helpers.damageTool(chestplate, player, Ability.ELYTRA);
                    return false;
                }
            }
            if (chestplate.getItem() instanceof ToggleableTool toggleableTool && toggleableTool.canUseAbilityAndDurability(chestplate, Ability.LAVAIMMUNITY)) {
                if (source.is(DamageTypes.LAVA) || source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)) {
                    Helpers.damageTool(chestplate, player, Ability.LAVAIMMUNITY);
                    return false;
                }
            }
            if (chestplate.getItem() instanceof ToggleableTool toggleableTool && toggleableTool.hasAbility(Ability.INVULNERABILITY)) {
                int activeCooldown = ToggleableTool.getCooldown(chestplate, Ability.INVULNERABILITY, true);
                if (activeCooldown != -1) {
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean allowDeath(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayer player) {
            ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
            int currentCooldown = ToggleableTool.getAnyCooldown(chestplate, Ability.DEATHPROTECTION);
            if (currentCooldown == -1) {
                if (chestplate.getItem() instanceof ToggleableTool toggleableTool && toggleableTool.canUseAbilityAndDurability(chestplate, Ability.DEATHPROTECTION)) {
                    AbilityParams abilityParams = toggleableTool.getAbilityParams(Ability.DEATHPROTECTION);
                    ToggleableTool.addCooldown(chestplate, Ability.DEATHPROTECTION, abilityParams.cooldown, false);
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                    Helpers.damageTool(chestplate, player, Ability.DEATHPROTECTION);
                    player.setHealth(10.0F);
                    return false;
                }
            }
            ItemStack totemStack = findTotem(player);
            if (!totemStack.isEmpty()) {
                CompoundTag deathData = new CompoundTag();
                deathData.put("direDeathData", NBTHelpers.globalVec3ToNBT(player.level().dimension(), player.position()));
                player.setData(JDTRegistration.DEATH_DATA, deathData);
                totemStack.shrink(1);
            }
        }
        return true;
    }

    private static ItemStack findTotem(ServerPlayer player) {
        for (ItemStack itemStack : player.getInventory().getNonEquipmentItems()) {
            if (itemStack.getItem() == JDTRegistration.TotemOfDeathRecall.get() && TotemOfDeathRecall.getBoundTo(itemStack) == null) {
                return itemStack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void onPlayerClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        if (oldPlayer.level().isClientSide() || alive) return;
        CompoundTag deathData = oldPlayer.getData(JDTRegistration.DEATH_DATA);
        if (deathData.contains("direDeathData")) {
            NBTHelpers.GlobalVec3 boundTo = NBTHelpers.nbtToGlobalVec3(deathData.getCompoundOrEmpty("direDeathData"));
            ItemStack totemStack = new ItemStack(JDTRegistration.TotemOfDeathRecall.get());
            TotemOfDeathRecall.setBoundTo(totemStack, boundTo);
            newPlayer.getInventory().add(totemStack);
        }
    }
}
