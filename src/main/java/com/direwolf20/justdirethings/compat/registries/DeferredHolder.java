package com.direwolf20.justdirethings.compat.registries;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final ResourceKey<R> key;
    private final Supplier<T> supplier;
    private T cached;
    private Holder<R> holder;

    public DeferredHolder(ResourceKey<R> key, Supplier<T> supplier) {
        this.key = key;
        this.supplier = supplier;
    }

    public void bind(T value, Holder<R> holder) {
        this.cached = value;
        this.holder = holder;
    }

    @Override
    public T get() {
        if (cached == null) {
            cached = supplier.get();
        }
        return cached;
    }

    /** The registry's own holder. {@code Holder} is sealed, so this class cannot be one itself. */
    public Holder<R> getDelegate() {
        return holder;
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    public Identifier getId() {
        return key.identifier();
    }
}
