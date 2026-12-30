package com.direwolf20.justdirethings.compat.transfer;

import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;

/**
 * Fabric-backed counterpart to NeoForge 26.1's {@code ResourceHandler<T>}.
 * Participates in Fabric Transfer API transactions via {@link TransactionContext}.
 */
public interface ResourceHandler<T> {
    int size();

    T getResource(int index);

    long getAmountAsLong(int index);

    default int getAmountAsInt(int index) {
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, getAmountAsLong(index)));
    }

    long getCapacityAsLong(int index, T resource);

    default int getCapacityAsInt(int index, T resource) {
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, getCapacityAsLong(index, resource)));
    }

    boolean isValid(int index, T resource);

    int insert(int index, T resource, int amount, TransactionContext transaction);

    default int insert(T resource, int amount, TransactionContext transaction) {
        int remaining = amount;
        int inserted = 0;
        for (int i = 0; i < size() && remaining > 0; i++) {
            int moved = insert(i, resource, remaining, transaction);
            inserted += moved;
            remaining -= moved;
        }
        return inserted;
    }

    int extract(int index, T resource, int amount, TransactionContext transaction);

    default int extract(T resource, int amount, TransactionContext transaction) {
        int remaining = amount;
        int extracted = 0;
        for (int i = 0; i < size() && remaining > 0; i++) {
            int moved = extract(i, resource, remaining, transaction);
            extracted += moved;
            remaining -= moved;
        }
        return extracted;
    }

    @SuppressWarnings("unchecked")
    default boolean isEmpty(int index) {
        return getAmountAsLong(index) <= 0;
    }
}
