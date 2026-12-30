package com.direwolf20.justdirethings.compat.transfer.energy;

import com.direwolf20.justdirethings.compat.transfer.TransferPreconditions;
import com.direwolf20.justdirethings.compat.transfer.transaction.SnapshotJournal;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SimpleEnergyHandler implements EnergyHandler, com.direwolf20.justdirethings.compat.attachments.AttachmentType.ValueIOSerializable {
    protected int energy;
    protected int capacity;
    protected int maxInsert;
    protected int maxExtract;
    private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
        @Override
        protected Integer createSnapshot() {
            return energy;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            energy = snapshot;
        }

        @Override
        protected void onRootCommit(Integer originalState) {
            onEnergyChanged(originalState);
        }
    };

    public SimpleEnergyHandler(int capacity) {
        this(capacity, capacity, capacity, 0);
    }

    public SimpleEnergyHandler(int capacity, int maxInsert, int maxExtract) {
        this(capacity, maxInsert, maxExtract, 0);
    }

    public SimpleEnergyHandler(int capacity, int maxInsert, int maxExtract, int energy) {
        this.capacity = capacity;
        this.maxInsert = maxInsert;
        this.maxExtract = maxExtract;
        this.energy = Math.max(0, Math.min(capacity, energy));
    }

    public void set(int energy) {
        int prev = this.energy;
        this.energy = Math.max(0, Math.min(capacity, energy));
        if (this.energy != prev) {
            onEnergyChanged(prev);
        }
    }

    protected void onEnergyChanged(int previousAmount) {
    }

    @Override
    public long getAmountAsLong() {
        return energy;
    }

    @Override
    public long getCapacityAsLong() {
        return capacity;
    }

    @Override
    public int insert(int maxAmount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(maxAmount);
        int inserted = Math.min(capacity - energy, Math.min(maxInsert, maxAmount));
        if (inserted > 0) {
            journal.updateSnapshots(transaction);
            energy += inserted;
        }
        return inserted;
    }

    @Override
    public int extract(int maxAmount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(maxAmount);
        int extracted = Math.min(energy, Math.min(maxExtract, maxAmount));
        if (extracted > 0) {
            journal.updateSnapshots(transaction);
            energy -= extracted;
        }
        return extracted;
    }

    public void serialize(ValueOutput output) {
        output.putInt("energy", energy);
    }

    public void deserialize(ValueInput input) {
        this.energy = Math.max(0, Math.min(capacity, input.getIntOr("energy", 0)));
    }
}
