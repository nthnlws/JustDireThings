package com.direwolf20.justdirethings.compat.transfer;

import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;

import java.util.Objects;

public final class ResourceHandlerUtil {
    private ResourceHandlerUtil() {
    }

    /**
     * Inserts preferring existing non-empty matching slots before empty slots.
     */
    public static <T> int insertStacking(ResourceHandler<T> handler, T resource, int amount, TransactionContext transaction) {
        if (amount <= 0) return 0;
        int remaining = amount;
        int inserted = 0;

        // Pass 1: merge into slots already holding the same resource
        for (int i = 0; i < handler.size() && remaining > 0; i++) {
            if (handler.getAmountAsLong(i) > 0 && Objects.equals(handler.getResource(i), resource)) {
                int moved = handler.insert(i, resource, remaining, transaction);
                inserted += moved;
                remaining -= moved;
            }
        }
        // Pass 2: insert into empty slots
        for (int i = 0; i < handler.size() && remaining > 0; i++) {
            if (handler.getAmountAsLong(i) <= 0) {
                int moved = handler.insert(i, resource, remaining, transaction);
                inserted += moved;
                remaining -= moved;
            }
        }
        return inserted;
    }

    public static <T> boolean isEmpty(ResourceHandler<T> handler) {
        for (int i = 0; i < handler.size(); i++) {
            if (handler.getAmountAsLong(i) > 0) return false;
        }
        return true;
    }
}
