package com.direwolf20.justdirethings.compat.transfer.energy;

import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;

public interface EnergyHandler {
    long getAmountAsLong();

    default int getAmountAsInt() {
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, getAmountAsLong()));
    }

    long getCapacityAsLong();

    default int getCapacityAsInt() {
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, getCapacityAsLong()));
    }

    int insert(int maxAmount, TransactionContext transaction);

    int extract(int maxAmount, TransactionContext transaction);
}
