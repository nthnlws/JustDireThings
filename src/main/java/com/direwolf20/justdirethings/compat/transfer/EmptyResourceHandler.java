package com.direwolf20.justdirethings.compat.transfer;

import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;

public final class EmptyResourceHandler<T> implements ResourceHandler<T> {
    private static final EmptyResourceHandler<?> INSTANCE = new EmptyResourceHandler<>();

    private EmptyResourceHandler() {
    }

    @SuppressWarnings("unchecked")
    public static <T> ResourceHandler<T> instance() {
        return (ResourceHandler<T>) INSTANCE;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public T getResource(int index) {
        throw new IndexOutOfBoundsException(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        throw new IndexOutOfBoundsException(index);
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        throw new IndexOutOfBoundsException(index);
    }

    @Override
    public boolean isValid(int index, T resource) {
        return false;
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        return 0;
    }
}
