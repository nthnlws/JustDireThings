package com.direwolf20.justdirethings.compat.transfer;

import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;

public class RangedResourceHandler<T> implements ResourceHandler<T> {
    private final ResourceHandler<T> delegate;
    private final int start;
    private final int endExclusive;

    public RangedResourceHandler(ResourceHandler<T> delegate, int start, int endExclusive) {
        if (start < 0 || endExclusive < start || endExclusive > delegate.size()) {
            throw new IllegalArgumentException("Invalid range [" + start + ", " + endExclusive + ") for size " + delegate.size());
        }
        this.delegate = delegate;
        this.start = start;
        this.endExclusive = endExclusive;
    }

    public static <T> ResourceHandler<T> of(ResourceHandler<T> delegate, int start, int endExclusive) {
        return new RangedResourceHandler<>(delegate, start, endExclusive);
    }

    public static <T> ResourceHandler<T> ofSingleIndex(ResourceHandler<T> delegate, int index) {
        return new RangedResourceHandler<>(delegate, index, index + 1);
    }

    private int remap(int index) {
        TransferPreconditions.checkIndex(index, size());
        return start + index;
    }

    @Override
    public int size() {
        return endExclusive - start;
    }

    @Override
    public T getResource(int index) {
        return delegate.getResource(remap(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return delegate.getAmountAsLong(remap(index));
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        return delegate.getCapacityAsLong(remap(index), resource);
    }

    @Override
    public boolean isValid(int index, T resource) {
        return delegate.isValid(remap(index), resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        return delegate.insert(remap(index), resource, amount, transaction);
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        return delegate.extract(remap(index), resource, amount, transaction);
    }
}
