package com.direwolf20.justdirethings.compat.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class FluidType {
    private final Properties properties;

    public FluidType(Properties properties) {
        this.properties = properties;
    }

    public Properties getProperties() {
        return properties;
    }

    public int getLightLevel() {
        return properties.lightLevel;
    }

    public int getDensity() {
        return properties.density;
    }

    public int getViscosity() {
        return properties.viscosity;
    }

    public int getTemperature() {
        return properties.temperature;
    }

    public boolean isLighterThanAir() {
        return properties.density < 0;
    }

    public Component getDescription() {
        return Component.translatable(properties.descriptionId != null ? properties.descriptionId : "block.minecraft.water");
    }

    public Component getDescription(FluidStack stack) {
        if (properties.descriptionId != null) {
            return Component.translatable(properties.descriptionId);
        }
        var key = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        return Component.translatable("block." + key.getNamespace() + "." + key.getPath());
    }

    public boolean isVaporizedOnPlacement(Level level, BlockPos pos, FluidStack fluidStack) {
        return false;
    }

    public boolean canConvertToSource(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.LevelReader reader, BlockPos pos) {
        return properties.canConvertToSource;
    }

    public void onVaporize(@Nullable Player player, Level level, BlockPos pos, FluidStack fluidStack) {
        level.playSound(player, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
    }

    @Nullable
    public SoundEvent getSound(@Nullable Player player, Level level, BlockPos pos, String action) {
        return properties.sounds.get(action);
    }

    @Nullable
    public SoundEvent getSound(String action) {
        return properties.sounds.get(action);
    }

    public static class Properties {
        int lightLevel = 0;
        int density = 1000;
        int viscosity = 1000;
        int temperature = 300;
        double motionScale = 0.014;
        boolean canPushEntity = true;
        boolean canSwim = true;
        boolean canDrown = true;
        boolean canExtinguish = false;
        boolean canConvertToSource = false;
        boolean supportsBoating = false;
        boolean canHydrate = false;
        float fallDistanceModifier = 0.5F;
        String descriptionId;
        Rarity rarity = Rarity.COMMON;
        final Map<String, SoundEvent> sounds = new HashMap<>();

        public static Properties create() {
            return new Properties();
        }

        public Properties lightLevel(int v) { this.lightLevel = v; return this; }
        public Properties density(int v) { this.density = v; return this; }
        public Properties viscosity(int v) { this.viscosity = v; return this; }
        public Properties temperature(int v) { this.temperature = v; return this; }
        public Properties motionScale(double v) { this.motionScale = v; return this; }
        public Properties canPushEntity(boolean v) { this.canPushEntity = v; return this; }
        public Properties canSwim(boolean v) { this.canSwim = v; return this; }
        public Properties canDrown(boolean v) { this.canDrown = v; return this; }
        public Properties canExtinguish(boolean v) { this.canExtinguish = v; return this; }
        public Properties canConvertToSource(boolean v) { this.canConvertToSource = v; return this; }
        public Properties supportsBoating(boolean v) { this.supportsBoating = v; return this; }
        public Properties canHydrate(boolean v) { this.canHydrate = v; return this; }
        public Properties fallDistanceModifier(float v) { this.fallDistanceModifier = v; return this; }
        public Properties descriptionId(String v) { this.descriptionId = v; return this; }
        public Properties rarity(Rarity v) { this.rarity = v; return this; }
        public Properties sound(String action, SoundEvent sound) { this.sounds.put(action, sound); return this; }
    }

    public static final FluidType WATER = new FluidType(Properties.create().descriptionId("block.minecraft.water").sound("bucket_fill", SoundEvents.BUCKET_FILL).sound("bucket_empty", SoundEvents.BUCKET_EMPTY));
    public static final FluidType LAVA = new FluidType(Properties.create().descriptionId("block.minecraft.lava").temperature(1300).lightLevel(15).sound("bucket_fill", SoundEvents.BUCKET_FILL_LAVA).sound("bucket_empty", SoundEvents.BUCKET_EMPTY_LAVA));
    public static final FluidType EMPTY = new FluidType(Properties.create());

    public static FluidType forFluid(Fluid fluid) {
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) return WATER;
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) return LAVA;
        return EMPTY;
    }
}
