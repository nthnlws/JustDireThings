package com.direwolf20.justdirethings.compat.transfer;

import java.util.Objects;

public final class TransferPreconditions {
    private TransferPreconditions() {
    }

    public static void checkNonNegative(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be non-negative: " + amount);
        }
    }

    public static void checkNonNegative(long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be non-negative: " + amount);
        }
    }

    public static void checkNonEmptyNonNegative(Object resource, int amount) {
        Objects.requireNonNull(resource, "Resource must not be null");
        checkNonNegative(amount);
    }

    public static void checkIndex(int index, int size) {
        Objects.checkIndex(index, size);
    }
}
