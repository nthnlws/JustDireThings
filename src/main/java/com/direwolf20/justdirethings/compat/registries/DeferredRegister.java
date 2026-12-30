package com.direwolf20.justdirethings.compat.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class DeferredRegister<T> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String modId;
    private final List<DeferredHolder<T, ? extends T>> entries = new ArrayList<>();
    private final List<Runnable> registrations = new ArrayList<>();
    private boolean registered = false;

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        this.registryKey = registryKey;
        this.modId = modId;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        return new DeferredRegister<>(registryKey, modId);
    }

    public static Blocks createBlocks(String modId) {
        return new Blocks(modId);
    }

    public static Items createItems(String modId) {
        return new Items(modId);
    }

    public static DataComponents createDataComponents(ResourceKey<? extends Registry<net.minecraft.core.component.DataComponentType<?>>> key, String modId) {
        return new DataComponents(key, modId);
    }

    @SuppressWarnings("unchecked")
    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        Identifier id = Identifier.fromNamespaceAndPath(modId, name);
        ResourceKey<T> key = ResourceKey.create((ResourceKey<Registry<T>>) registryKey, id);
        DeferredHolder<T, I> deferred = new DeferredHolder<>(key, () -> (I) supplier.get());
        entries.add(deferred);
        Runnable action = () -> {
            Registry<T> registry = resolveRegistry();
            I value = deferred.get();
            if (registry != null) {
                Registry.register(registry, key, value);
                Holder<T> holder = registry.wrapAsHolder(value);
                deferred.bind(value, holder);
            } else {
                deferred.bind(value, null);
            }
        };
        if (registered) {
            action.run();
        } else {
            registrations.add(action);
        }
        return deferred;
    }

    @SuppressWarnings("unchecked")
    private Registry<T> resolveRegistry() {
        return (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
    }

    public void registerAll() {
        if (registered) return;
        registered = true;
        for (Runnable r : registrations) {
            r.run();
        }
        registrations.clear();
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public String getNamespace() {
        return modId;
    }

    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String modId) {
            super(Registries.BLOCK, modId);
        }

        public <B extends Block> DeferredHolder<Block, B> registerBlock(String name, Function<BlockBehaviour.Properties, B> factory, java.util.function.Supplier<BlockBehaviour.Properties> props) {
            Identifier id = Identifier.fromNamespaceAndPath(getNamespace(), name);
            ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
            return register(name, () -> factory.apply(props.get().setId(key)));
        }

        public <B extends Block> DeferredHolder<Block, B> registerBlock(String name, Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties props) {
            return registerBlock(name, factory, () -> props);
        }

        public DeferredHolder<Block, Block> registerSimpleBlock(String name, java.util.function.Supplier<BlockBehaviour.Properties> props) {
            return registerBlock(name, Block::new, props);
        }

        public DeferredHolder<Block, Block> registerSimpleBlock(String name, BlockBehaviour.Properties props) {
            return registerBlock(name, Block::new, () -> props);
        }
    }

    public static class Items extends DeferredRegister<Item> {
        protected Items(String modId) {
            super(Registries.ITEM, modId);
        }

        public <I extends Item> DeferredHolder<Item, I> registerItem(String name, Function<Item.Properties, I> factory, java.util.function.Supplier<Item.Properties> props) {
            Identifier id = Identifier.fromNamespaceAndPath(getNamespace(), name);
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
            return register(name, () -> factory.apply(props.get().setId(key)));
        }

        public <I extends Item> DeferredHolder<Item, I> registerItem(String name, Function<Item.Properties, I> factory, Item.Properties props) {
            return registerItem(name, factory, () -> props);
        }

        public <I extends Item> DeferredHolder<Item, I> registerItem(String name, Function<Item.Properties, I> factory) {
            return registerItem(name, factory, Item.Properties::new);
        }

        public DeferredHolder<Item, BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, java.util.function.Supplier<Item.Properties> props) {
            return registerItem(name, p -> new BlockItem(block.get(), p.useBlockDescriptionPrefix()), props);
        }

        public DeferredHolder<Item, BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Item.Properties props) {
            return registerSimpleBlockItem(name, block, () -> props);
        }

        public DeferredHolder<Item, BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return registerSimpleBlockItem(name, block, Item.Properties::new);
        }

        public DeferredHolder<Item, BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ? extends Block> block) {
            return registerSimpleBlockItem(block.getId().getPath(), block, Item.Properties::new);
        }

        public DeferredHolder<Item, BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ? extends Block> block, Item.Properties props) {
            return registerSimpleBlockItem(block.getId().getPath(), block, () -> props);
        }
    }

    public static class DataComponents extends DeferredRegister<net.minecraft.core.component.DataComponentType<?>> {
        protected DataComponents(ResourceKey<? extends Registry<net.minecraft.core.component.DataComponentType<?>>> key, String modId) {
            super(key, modId);
        }

        public <D> DeferredHolder<net.minecraft.core.component.DataComponentType<?>, net.minecraft.core.component.DataComponentType<D>> registerComponentType(
                String name,
                java.util.function.UnaryOperator<net.minecraft.core.component.DataComponentType.Builder<D>> builder) {
            return register(name, () -> builder.apply(net.minecraft.core.component.DataComponentType.builder()).build());
        }
    }
}
