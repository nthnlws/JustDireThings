package com.direwolf20.justdirethings.compat.transfer;

import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;

import java.util.function.Supplier;

public class DelegatingResourceHandler<T> implements ResourceHandler<T> {
    private final Supplier<ResourceHandler<T>> backing;

    public DelegatingResourceHandler(ResourceHandler<T> backing) {
        this(() -> backing);
    }

    public DelegatingResourceHandler(Supplier<ResourceHandler<T>> backing) {
        this.backing = backing;
    }

    protected ResourceHandler<T> delegate() {
        return backing.get();
    }

    @Override
    public int size() {
        return delegate().size();
    }

    @Override
    public T getResource(int index) {
        return delegate().getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        return delegate().getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        return delegate().getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, T resource) {
        return delegate().isValid(index, resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        return delegate().insert(index, resource, amount, transaction);
    }

    @Override
    public int insert(T resource, int amount, TransactionContext transaction) {
        return delegate().insert(resource, amount, transaction);
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        return delegate().extract(index, resource, amount, transaction);
    }

    @Override
    public int extract(T resource, int amount, TransactionContext transaction) {
        return delegate().extract(resource, amount, transaction);
    }
}
