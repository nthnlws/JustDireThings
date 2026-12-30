package com.direwolf20.justdirethings.compat.transfer.fluid;

import com.direwolf20.justdirethings.compat.fluids.FluidStack;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.TransferPreconditions;
import com.direwolf20.justdirethings.compat.transfer.transaction.SnapshotJournal;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class FluidStacksResourceHandler implements ResourceHandler<FluidResource>, com.direwolf20.justdirethings.compat.attachments.AttachmentType.ValueIOSerializable {
    protected final NonNullList<FluidStack> stacks;
    protected final int capacity;
    private final List<SnapshotJournal<FluidStack>> journals;

    public FluidStacksResourceHandler(int size, int capacity) {
        this.stacks = NonNullList.withSize(size, FluidStack.EMPTY);
        this.capacity = capacity;
        this.journals = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final int slot = i;
            journals.add(new SnapshotJournal<>() {
                @Override
                protected FluidStack createSnapshot() {
                    return stacks.get(slot).copy();
                }

                @Override
                protected void revertToSnapshot(FluidStack snapshot) {
                    stacks.set(slot, snapshot);
                }

                @Override
                protected void onRootCommit(FluidStack originalState) {
                    onContentsChanged(slot, originalState);
                }
            });
        }
    }

    protected void onContentsChanged(int index, FluidStack previousContents) {
    }

    @Override
    public int size() {
        return stacks.size();
    }

    public void set(int index, FluidResource resource, int amount) {
        TransferPreconditions.checkIndex(index, size());
        FluidStack previous = stacks.get(index).copy();
        stacks.set(index, (resource.isEmpty() || amount <= 0) ? FluidStack.EMPTY : resource.toStack(Math.min(capacity, amount)));
        onContentsChanged(index, previous);
    }

    @Override
    public FluidResource getResource(int index) {
        TransferPreconditions.checkIndex(index, size());
        return FluidResource.of(stacks.get(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        TransferPreconditions.checkIndex(index, size());
        return stacks.get(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        TransferPreconditions.checkIndex(index, size());
        return capacity;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return true;
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0 || !isValid(index, resource)) return 0;

        FluidStack existing = stacks.get(index);
        if (existing.isEmpty()) {
            int inserted = Math.min(amount, capacity);
            if (inserted > 0) {
                journals.get(index).updateSnapshots(transaction);
                stacks.set(index, resource.toStack(inserted));
            }
            return inserted;
        }
        if (!FluidResource.of(existing).equals(resource)) return 0;
        int inserted = Math.min(amount, Math.max(0, capacity - existing.getAmount()));
        if (inserted > 0) {
            journals.get(index).updateSnapshots(transaction);
            FluidStack next = existing.copy();
            next.grow(inserted);
            stacks.set(index, next);
        }
        return inserted;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0) return 0;

        FluidStack existing = stacks.get(index);
        if (existing.isEmpty() || !FluidResource.of(existing).equals(resource)) return 0;
        int extracted = Math.min(amount, existing.getAmount());
        if (extracted > 0) {
            journals.get(index).updateSnapshots(transaction);
            FluidStack next = existing.copy();
            next.shrink(extracted);
            stacks.set(index, next.isEmpty() ? FluidStack.EMPTY : next);
        }
        return extracted;
    }

    public void serialize(ValueOutput output) {
        ValueOutput.TypedOutputList<FluidStack> list = output.list("fluids", FluidStack.OPTIONAL_CODEC);
        for (int i = 0; i < stacks.size(); i++) {
            list.add(stacks.get(i));
        }
    }

    public void deserialize(ValueInput input) {
        ValueInput.TypedInputList<FluidStack> list = input.listOrEmpty("fluids", FluidStack.OPTIONAL_CODEC);
        int i = 0;
        for (FluidStack stack : list) {
            if (i >= stacks.size()) break;
            stacks.set(i++, stack == null ? FluidStack.EMPTY : stack);
        }
        while (i < stacks.size()) {
            stacks.set(i++, FluidStack.EMPTY);
        }
    }
}
