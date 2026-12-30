package com.direwolf20.justdirethings.compat.capabilities;

import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.energy.EnergyHandler;
import com.direwolf20.justdirethings.compat.transfer.fluid.FluidResource;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

import java.util.*;
import java.util.function.BiFunction;

public final class Capabilities {
    private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L; // 81

    private Capabilities() {
    }

    public static final class CapKey<T, C> {
        final String name;
        CapKey(String name) { this.name = name; }
    }

    @FunctionalInterface
    public interface BlockCapProvider<T, C> {
        @Nullable T get(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity be, @Nullable C context);
    }

    public static final class Item {
        public static final CapKey<ResourceHandler<ItemResource>, Direction> BLOCK = new CapKey<>("item_block");
        public static final CapKey<ResourceHandler<ItemResource>, ItemAccess> ITEM = new CapKey<>("item_item");
    }

    public static final class Fluid {
        public static final CapKey<ResourceHandler<FluidResource>, Direction> BLOCK = new CapKey<>("fluid_block");
        public static final CapKey<ResourceHandler<FluidResource>, ItemAccess> ITEM = new CapKey<>("fluid_item");
    }

    public static final class Energy {
        public static final CapKey<EnergyHandler, Direction> BLOCK = new CapKey<>("energy_block");
        public static final CapKey<EnergyHandler, ItemAccess> ITEM = new CapKey<>("energy_item");
    }

    private static final Map<Block, BlockCapProvider<ResourceHandler<ItemResource>, Direction>> ITEM_BLOCK_PROVIDERS = new IdentityHashMap<>();
    private static final Map<Block, BlockCapProvider<ResourceHandler<FluidResource>, Direction>> FLUID_BLOCK_PROVIDERS = new IdentityHashMap<>();
    private static final Map<Block, BlockCapProvider<EnergyHandler, Direction>> ENERGY_BLOCK_PROVIDERS = new IdentityHashMap<>();

    private static final Map<net.minecraft.world.item.Item, BiFunction<ItemStack, ItemAccess, ResourceHandler<ItemResource>>> ITEM_ITEM_PROVIDERS = new IdentityHashMap<>();
    private static final Map<net.minecraft.world.item.Item, BiFunction<ItemStack, ItemAccess, ResourceHandler<FluidResource>>> FLUID_ITEM_PROVIDERS = new IdentityHashMap<>();
    private static final Map<net.minecraft.world.item.Item, BiFunction<ItemStack, ItemAccess, EnergyHandler>> ENERGY_ITEM_PROVIDERS = new IdentityHashMap<>();

    public static void registerItemBlock(BlockCapProvider<ResourceHandler<ItemResource>, Direction> provider, Block... blocks) {
        for (Block b : blocks) {
            ITEM_BLOCK_PROVIDERS.put(b, provider);
            ItemStorage.SIDED.registerForBlocks((world, pos, state, be, dir) -> {
                ResourceHandler<ItemResource> h = provider.get(world, pos, state, be, dir);
                return h == null ? null : toFabricItemStorage(h);
            }, b);
        }
    }

    public static void registerFluidBlock(BlockCapProvider<ResourceHandler<FluidResource>, Direction> provider, Block... blocks) {
        for (Block b : blocks) {
            FLUID_BLOCK_PROVIDERS.put(b, provider);
            FluidStorage.SIDED.registerForBlocks((world, pos, state, be, dir) -> {
                ResourceHandler<FluidResource> h = provider.get(world, pos, state, be, dir);
                return h == null ? null : toFabricFluidStorage(h);
            }, b);
        }
    }

    public static void registerEnergyBlock(BlockCapProvider<EnergyHandler, Direction> provider, Block... blocks) {
        for (Block b : blocks) {
            ENERGY_BLOCK_PROVIDERS.put(b, provider);
            EnergyStorage.SIDED.registerForBlocks((world, pos, state, be, dir) -> {
                EnergyHandler h = provider.get(world, pos, state, be, dir);
                return h == null ? null : toTeamRebornEnergy(h);
            }, b);
        }
    }

    public static void registerItemItem(BiFunction<ItemStack, ItemAccess, ResourceHandler<ItemResource>> provider, net.minecraft.world.item.Item... items) {
        for (net.minecraft.world.item.Item item : items) {
            ITEM_ITEM_PROVIDERS.put(item, provider);
        }
    }

    public static void registerFluidItem(BiFunction<ItemStack, ItemAccess, ResourceHandler<FluidResource>> provider, net.minecraft.world.item.Item... items) {
        for (net.minecraft.world.item.Item item : items) {
            FLUID_ITEM_PROVIDERS.put(item, provider);
        }
    }

    public static void registerEnergyItem(BiFunction<ItemStack, ItemAccess, EnergyHandler> provider, net.minecraft.world.item.Item... items) {
        for (net.minecraft.world.item.Item item : items) {
            ENERGY_ITEM_PROVIDERS.put(item, provider);
        }
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <T, C> T getBlockCapability(CapKey<T, C> key, Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity be, @Nullable C context) {
        if (level == null) return null;
        if (state == null) state = level.getBlockState(pos);
        if (be == null) be = level.getBlockEntity(pos);
        Direction dir = context instanceof Direction d ? d : null;

        if (key == Item.BLOCK) {
            var p = ITEM_BLOCK_PROVIDERS.get(state.getBlock());
            if (p != null) return (T) p.get(level, pos, state, be, dir);
            Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, state, be, dir);
            return storage == null ? null : (T) fromFabricItemStorage(storage);
        }
        if (key == Fluid.BLOCK) {
            var p = FLUID_BLOCK_PROVIDERS.get(state.getBlock());
            if (p != null) return (T) p.get(level, pos, state, be, dir);
            Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, pos, state, be, dir);
            return storage == null ? null : (T) fromFabricFluidStorage(storage);
        }
        if (key == Energy.BLOCK) {
            var p = ENERGY_BLOCK_PROVIDERS.get(state.getBlock());
            if (p != null) return (T) p.get(level, pos, state, be, dir);
            EnergyStorage storage = EnergyStorage.SIDED.find(level, pos, state, be, dir);
            return storage == null ? null : (T) fromTeamRebornEnergy(storage);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <T> T getItemCapability(CapKey<T, ItemAccess> key, ItemStack stack, @Nullable ItemAccess access) {
        if (stack == null || stack.isEmpty()) return null;
        ItemAccess ia = access != null ? access : ItemAccess.forStack(stack);
        if (key == Item.ITEM) {
            var p = ITEM_ITEM_PROVIDERS.get(stack.getItem());
            return p == null ? null : (T) p.apply(stack, ia);
        }
        if (key == Fluid.ITEM) {
            var p = FLUID_ITEM_PROVIDERS.get(stack.getItem());
            return p == null ? null : (T) p.apply(stack, ia);
        }
        if (key == Energy.ITEM) {
            var p = ENERGY_ITEM_PROVIDERS.get(stack.getItem());
            return p == null ? null : (T) p.apply(stack, ia);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <T> T lookupItemAccess(Object capability, ItemAccess access) {
        if (capability instanceof CapKey<?, ?> key) {
            ItemResource res = access.getResource();
            if (res.isEmpty()) return null;
            return getItemCapability((CapKey<T, ItemAccess>) key, res.toStack(access.getAmount()), access);
        }
        return null;
    }

    // ---- Fabric Transfer API Adapters ----

    public static Storage<ItemVariant> toFabricItemStorage(ResourceHandler<ItemResource> handler) {
        return new Storage<>() {
            @Override
            public long insert(ItemVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                int amt = (int) Math.min(Integer.MAX_VALUE, maxAmount);
                return handler.insert(ItemResource.of(resource), amt, TransactionContext.wrap(transaction));
            }

            @Override
            public long extract(ItemVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                int amt = (int) Math.min(Integer.MAX_VALUE, maxAmount);
                return handler.extract(ItemResource.of(resource), amt, TransactionContext.wrap(transaction));
            }

            @Override
            public Iterator<StorageView<ItemVariant>> iterator() {
                List<StorageView<ItemVariant>> views = new ArrayList<>(handler.size());
                for (int i = 0; i < handler.size(); i++) {
                    final int idx = i;
                    views.add(new SingleSlotStorage<>() {
                        @Override
                        public long insert(ItemVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                            return handler.insert(idx, ItemResource.of(resource), (int) Math.min(Integer.MAX_VALUE, maxAmount), TransactionContext.wrap(transaction));
                        }

                        @Override
                        public long extract(ItemVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                            return handler.extract(idx, ItemResource.of(resource), (int) Math.min(Integer.MAX_VALUE, maxAmount), TransactionContext.wrap(transaction));
                        }

                        @Override
                        public boolean isResourceBlank() {
                            return handler.getResource(idx).isEmpty();
                        }

                        @Override
                        public ItemVariant getResource() {
                            return handler.getResource(idx).toVariant();
                        }

                        @Override
                        public long getAmount() {
                            return handler.getAmountAsLong(idx);
                        }

                        @Override
                        public long getCapacity() {
                            return handler.getCapacityAsLong(idx, handler.getResource(idx));
                        }
                    });
                }
                return views.iterator();
            }
        };
    }

    public static ResourceHandler<ItemResource> fromFabricItemStorage(Storage<ItemVariant> storage) {
        return new ResourceHandler<>() {
            private List<StorageView<ItemVariant>> views() {
                List<StorageView<ItemVariant>> list = new ArrayList<>();
                for (StorageView<ItemVariant> v : storage) list.add(v);
                return list;
            }

            @Override
            public int size() {
                return views().size();
            }

            @Override
            public ItemResource getResource(int index) {
                var vs = views();
                return index < vs.size() ? ItemResource.of(vs.get(index).getResource()) : ItemResource.EMPTY;
            }

            @Override
            public long getAmountAsLong(int index) {
                var vs = views();
                return index < vs.size() ? vs.get(index).getAmount() : 0L;
            }

            @Override
            public long getCapacityAsLong(int index, ItemResource resource) {
                var vs = views();
                return index < vs.size() ? vs.get(index).getCapacity() : 0L;
            }

            @Override
            public boolean isValid(int index, ItemResource resource) {
                return true;
            }

            @Override
            public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
                return insert(resource, amount, transaction);
            }

            @Override
            public int insert(ItemResource resource, int amount, TransactionContext transaction) {
                if (resource.isEmpty() || amount <= 0) return 0;
                return (int) storage.insert(resource.toVariant(), amount, transaction.toFabric());
            }

            @Override
            public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
                var vs = views();
                if (index >= vs.size() || resource.isEmpty() || amount <= 0) return 0;
                return (int) vs.get(index).extract(resource.toVariant(), amount, transaction.toFabric());
            }

            @Override
            public int extract(ItemResource resource, int amount, TransactionContext transaction) {
                if (resource.isEmpty() || amount <= 0) return 0;
                return (int) storage.extract(resource.toVariant(), amount, transaction.toFabric());
            }
        };
    }

    public static Storage<FluidVariant> toFabricFluidStorage(ResourceHandler<FluidResource> handler) {
        return new Storage<>() {
            @Override
            public long insert(FluidVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
                if (mb <= 0) return 0;
                return handler.insert(FluidResource.of(resource), mb, TransactionContext.wrap(transaction)) * DROPLETS_PER_MB;
            }

            @Override
            public long extract(FluidVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
                if (mb <= 0) return 0;
                return handler.extract(FluidResource.of(resource), mb, TransactionContext.wrap(transaction)) * DROPLETS_PER_MB;
            }

            @Override
            public Iterator<StorageView<FluidVariant>> iterator() {
                List<StorageView<FluidVariant>> views = new ArrayList<>(handler.size());
                for (int i = 0; i < handler.size(); i++) {
                    final int idx = i;
                    views.add(new SingleSlotStorage<>() {
                        @Override
                        public long insert(FluidVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                            int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
                            if (mb <= 0) return 0;
                            return handler.insert(idx, FluidResource.of(resource), mb, TransactionContext.wrap(transaction)) * DROPLETS_PER_MB;
                        }

                        @Override
                        public long extract(FluidVariant resource, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                            int mb = (int) Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
                            if (mb <= 0) return 0;
                            return handler.extract(idx, FluidResource.of(resource), mb, TransactionContext.wrap(transaction)) * DROPLETS_PER_MB;
                        }

                        @Override
                        public boolean isResourceBlank() {
                            return handler.getResource(idx).isEmpty();
                        }

                        @Override
                        public FluidVariant getResource() {
                            return handler.getResource(idx).toVariant();
                        }

                        @Override
                        public long getAmount() {
                            return handler.getAmountAsLong(idx) * DROPLETS_PER_MB;
                        }

                        @Override
                        public long getCapacity() {
                            return handler.getCapacityAsLong(idx, handler.getResource(idx)) * DROPLETS_PER_MB;
                        }
                    });
                }
                return views.iterator();
            }
        };
    }

    public static ResourceHandler<FluidResource> fromFabricFluidStorage(Storage<FluidVariant> storage) {
        return new ResourceHandler<>() {
            private List<StorageView<FluidVariant>> views() {
                List<StorageView<FluidVariant>> list = new ArrayList<>();
                for (StorageView<FluidVariant> v : storage) list.add(v);
                return list;
            }

            @Override
            public int size() {
                return views().size();
            }

            @Override
            public FluidResource getResource(int index) {
                var vs = views();
                return index < vs.size() ? FluidResource.of(vs.get(index).getResource()) : FluidResource.EMPTY;
            }

            @Override
            public long getAmountAsLong(int index) {
                var vs = views();
                return index < vs.size() ? vs.get(index).getAmount() / DROPLETS_PER_MB : 0L;
            }

            @Override
            public long getCapacityAsLong(int index, FluidResource resource) {
                var vs = views();
                return index < vs.size() ? vs.get(index).getCapacity() / DROPLETS_PER_MB : 0L;
            }

            @Override
            public boolean isValid(int index, FluidResource resource) {
                return true;
            }

            @Override
            public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
                return insert(resource, amount, transaction);
            }

            @Override
            public int insert(FluidResource resource, int amount, TransactionContext transaction) {
                if (resource.isEmpty() || amount <= 0) return 0;
                return (int) (storage.insert(resource.toVariant(), amount * DROPLETS_PER_MB, transaction.toFabric()) / DROPLETS_PER_MB);
            }

            @Override
            public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
                var vs = views();
                if (index >= vs.size() || resource.isEmpty() || amount <= 0) return 0;
                return (int) (vs.get(index).extract(resource.toVariant(), amount * DROPLETS_PER_MB, transaction.toFabric()) / DROPLETS_PER_MB);
            }

            @Override
            public int extract(FluidResource resource, int amount, TransactionContext transaction) {
                if (resource.isEmpty() || amount <= 0) return 0;
                return (int) (storage.extract(resource.toVariant(), amount * DROPLETS_PER_MB, transaction.toFabric()) / DROPLETS_PER_MB);
            }
        };
    }

    public static EnergyStorage toTeamRebornEnergy(EnergyHandler handler) {
        return new EnergyStorage() {
            @Override
            public long insert(long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                return handler.insert((int) Math.min(Integer.MAX_VALUE, maxAmount), TransactionContext.wrap(transaction));
            }

            @Override
            public long extract(long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
                return handler.extract((int) Math.min(Integer.MAX_VALUE, maxAmount), TransactionContext.wrap(transaction));
            }

            @Override
            public long getAmount() {
                return handler.getAmountAsLong();
            }

            @Override
            public long getCapacity() {
                return handler.getCapacityAsLong();
            }
        };
    }

    public static EnergyHandler fromTeamRebornEnergy(EnergyStorage storage) {
        return new EnergyHandler() {
            @Override
            public long getAmountAsLong() {
                return storage.getAmount();
            }

            @Override
            public long getCapacityAsLong() {
                return storage.getCapacity();
            }

            @Override
            public int insert(int maxAmount, TransactionContext transaction) {
                return (int) Math.min(Integer.MAX_VALUE, storage.insert(maxAmount, transaction.toFabric()));
            }

            @Override
            public int extract(int maxAmount, TransactionContext transaction) {
                return (int) Math.min(Integer.MAX_VALUE, storage.extract(maxAmount, transaction.toFabric()));
            }
        };
    }
}
