package com.direwolf20.justdirethings.compat.registries;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class DeferredHolder<R, T extends R> implements Supplier<T>, Holder<R> {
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

    @Override
    public T value() {
        return get();
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    public Identifier getId() {
        return key.identifier();
    }

    public Holder<R> getDelegate() {
        return holder;
    }

    @Override
    public boolean isBound() {
        return holder != null ? holder.isBound() : cached != null;
    }

    @Override
    public boolean is(Identifier id) {
        return key.identifier().equals(id);
    }

    @Override
    public boolean is(ResourceKey<R> other) {
        return key.equals(other);
    }

    @Override
    public boolean is(Predicate<ResourceKey<R>> predicate) {
        return predicate.test(key);
    }

    @Override
    public boolean is(TagKey<R> tag) {
        return holder != null && holder.is(tag);
    }

    @Override
    public boolean is(Holder<R> other) {
        return holder != null ? holder.is(other) : other.unwrapKey().map(key::equals).orElse(false);
    }

    @Override
    public Stream<TagKey<R>> tags() {
        return holder != null ? holder.tags() : Stream.empty();
    }

    @Override
    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(key);
    }

    @Override
    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(key);
    }

    @Override
    public Kind kind() {
        return Kind.REFERENCE;
    }

    @Override
    public boolean canSerializeIn(HolderOwner<R> owner) {
        return holder != null && holder.canSerializeIn(owner);
    }

    @Override
    public net.minecraft.core.component.DataComponentMap components() {
        return holder != null ? holder.components() : net.minecraft.core.component.DataComponentMap.EMPTY;
    }

    @Override
    public boolean areComponentsBound() {
        return holder != null && holder.areComponentsBound();
    }
}
