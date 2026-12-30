package com.direwolf20.justdirethings.compat.transfer.item;

import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.TransferPreconditions;
import com.direwolf20.justdirethings.compat.transfer.transaction.SnapshotJournal;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class ItemStacksResourceHandler implements ResourceHandler<ItemResource>, com.direwolf20.justdirethings.compat.attachments.AttachmentType.ValueIOSerializable {
    protected final NonNullList<ItemStack> stacks;
    private final List<SnapshotJournal<ItemStack>> journals;

    public ItemStacksResourceHandler(int size) {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
        this.journals = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final int slot = i;
            journals.add(new SnapshotJournal<>() {
                @Override
                protected ItemStack createSnapshot() {
                    return stacks.get(slot).copy();
                }

                @Override
                protected void revertToSnapshot(ItemStack snapshot) {
                    stacks.set(slot, snapshot);
                }

                @Override
                protected void onRootCommit(ItemStack originalState) {
                    onContentsChanged(slot, originalState);
                }
            });
        }
    }

    protected void onContentsChanged(int index, ItemStack previousContents) {
    }

    @Override
    public int size() {
        return stacks.size();
    }

    public void set(int index, ItemResource resource, int amount) {
        TransferPreconditions.checkIndex(index, size());
        ItemStack previous = stacks.get(index).copy();
        stacks.set(index, (resource.isEmpty() || amount <= 0) ? ItemStack.EMPTY : resource.toStack(amount));
        onContentsChanged(index, previous);
    }

    public void setStackInSlot(int index, ItemStack stack) {
        TransferPreconditions.checkIndex(index, size());
        ItemStack previous = stacks.get(index).copy();
        stacks.set(index, stack == null ? ItemStack.EMPTY : stack.copy());
        onContentsChanged(index, previous);
    }

    public ItemStack getStackInSlot(int index) {
        TransferPreconditions.checkIndex(index, size());
        return stacks.get(index).copy();
    }

    protected int getCapacity(int index, ItemResource resource) {
        return resource.isEmpty() ? 64 : Math.min(64, resource.getMaxStackSize());
    }

    @Override
    public ItemResource getResource(int index) {
        TransferPreconditions.checkIndex(index, size());
        return ItemResource.of(stacks.get(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        TransferPreconditions.checkIndex(index, size());
        return stacks.get(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        TransferPreconditions.checkIndex(index, size());
        return getCapacity(index, resource);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return true;
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0 || !isValid(index, resource)) return 0;

        ItemStack existing = stacks.get(index);
        int limit = getCapacity(index, resource);
        if (existing.isEmpty()) {
            int inserted = Math.min(amount, limit);
            if (inserted > 0) {
                journals.get(index).updateSnapshots(transaction);
                stacks.set(index, resource.toStack(inserted));
            }
            return inserted;
        }
        if (!ItemResource.of(existing).equals(resource)) return 0;
        int inserted = Math.min(amount, Math.max(0, limit - existing.getCount()));
        if (inserted > 0) {
            journals.get(index).updateSnapshots(transaction);
            ItemStack next = existing.copy();
            next.grow(inserted);
            stacks.set(index, next);
        }
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0) return 0;

        ItemStack existing = stacks.get(index);
        if (existing.isEmpty() || !ItemResource.of(existing).equals(resource)) return 0;
        int extracted = Math.min(amount, existing.getCount());
        if (extracted > 0) {
            journals.get(index).updateSnapshots(transaction);
            ItemStack next = existing.copy();
            next.shrink(extracted);
            stacks.set(index, next.isEmpty() ? ItemStack.EMPTY : next);
        }
        return extracted;
    }

    public void serialize(ValueOutput output) {
        ValueOutput.TypedOutputList<ItemStack> list = output.list("items", ItemStack.OPTIONAL_CODEC);
        for (int i = 0; i < stacks.size(); i++) {
            list.add(stacks.get(i));
        }
    }

    public void deserialize(ValueInput input) {
        ValueInput.TypedInputList<ItemStack> list = input.listOrEmpty("items", ItemStack.OPTIONAL_CODEC);
        int i = 0;
        for (ItemStack stack : list) {
            if (i >= stacks.size()) break;
            stacks.set(i++, stack == null ? ItemStack.EMPTY : stack);
        }
        while (i < stacks.size()) {
            stacks.set(i++, ItemStack.EMPTY);
        }
    }
}
