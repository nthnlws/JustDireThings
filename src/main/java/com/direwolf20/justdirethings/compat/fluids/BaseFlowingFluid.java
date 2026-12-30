package com.direwolf20.justdirethings.compat.fluids;

import com.direwolf20.justdirethings.JustDireThings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import java.util.Optional;
import java.util.function.Supplier;

/** A mod fluid. Since 26.4 one fluid covers both the source and flowing states. */
public abstract class BaseFlowingFluid extends FlowingFluid {
    private final Supplier<? extends FluidType> fluidType;
    private final Supplier<? extends LiquidBlock> block;
    private final int slopeFindDistance;
    private final int levelDecreasePerBlock;
    private final int tickRate;

    protected BaseFlowingFluid(Properties properties) {
        super(properties.toVanilla());
        this.fluidType = properties.fluidType;
        this.block = properties.block;
        this.slopeFindDistance = properties.slopeFindDistance;
        this.levelDecreasePerBlock = properties.levelDecreasePerBlock;
        this.tickRate = properties.tickRate;
    }

    public FluidType getFluidType() {
        return fluidType.get();
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity be = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, be);
    }

    @Override
    public int getSlopeFindDistance(LevelReader level) {
        return slopeFindDistance;
    }

    @Override
    public int getDropOff(LevelReader level) {
        return levelDecreasePerBlock;
    }

    @Override
    public boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
        return direction == Direction.DOWN && !other.is(this);
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return tickRate;
    }

    @Override
    public BlockState createLegacyBlock(FluidState state) {
        if (block != null) {
            return block.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
        }
        return Blocks.AIR.defaultBlockState();
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.ofNullable(getFluidType().getSound("bucket_fill")).or(() -> Optional.of(SoundEvents.BUCKET_FILL));
    }

    public static class Properties {
        final Supplier<? extends FluidType> fluidType;
        ResourceKey<Item> bucket;
        Supplier<? extends LiquidBlock> block;
        int slopeFindDistance = 4;
        int levelDecreasePerBlock = 1;
        float explosionResistance = 100.0F;
        int tickRate = 5;

        public Properties(Supplier<? extends FluidType> fluidType) {
            this.fluidType = fluidType;
        }

        public Properties bucket(String name) {
            this.bucket = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(JustDireThings.MODID, name));
            return this;
        }
        public Properties block(Supplier<? extends LiquidBlock> block) { this.block = block; return this; }
        public Properties slopeFindDistance(int v) { this.slopeFindDistance = v; return this; }
        public Properties levelDecreasePerBlock(int v) { this.levelDecreasePerBlock = v; return this; }
        public Properties explosionResistance(float v) { this.explosionResistance = v; return this; }
        public Properties tickRate(int v) { this.tickRate = v; return this; }

        Fluid.Properties toVanilla() {
            Fluid.Properties properties = Fluid.Properties.of().explosionResistance(explosionResistance);
            return bucket != null ? properties.bucketItem(bucket) : properties;
        }
    }
}
