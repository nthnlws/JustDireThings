package com.direwolf20.justdirethings.compat.transfer.item;

import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.TransferPreconditions;
import com.direwolf20.justdirethings.compat.transfer.transaction.SnapshotJournal;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PlayerInventoryWrapper implements ResourceHandler<ItemResource> {
    private final Inventory inventory;
    private final List<SnapshotJournal<ItemStack>> journals;

    private PlayerInventoryWrapper(Inventory inventory) {
        this.inventory = inventory;
        int sz = inventory.getContainerSize();
        this.journals = new ArrayList<>(sz);
        for (int i = 0; i < sz; i++) {
            final int slot = i;
            journals.add(new SnapshotJournal<>() {
                @Override
                protected ItemStack createSnapshot() {
                    return inventory.getItem(slot).copy();
                }

                @Override
                protected void revertToSnapshot(ItemStack snapshot) {
                    inventory.setItem(slot, snapshot);
                }
            });
        }
    }

    public static PlayerInventoryWrapper of(Player player) {
        return new PlayerInventoryWrapper(player.getInventory());
    }

    public static PlayerInventoryWrapper of(Inventory inventory) {
        return new PlayerInventoryWrapper(inventory);
    }

    public void placeItemBackInInventory(ItemResource resource, int amount, TransactionContext tx) {
        if (resource.isEmpty() || amount <= 0) return;
        inventory.placeItemBackInInventory(resource.toStack(amount), net.minecraft.util.Prediction.SERVER_ONLY);
    }

    @Override
    public int size() {
        return inventory.getContainerSize();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(inventory.getItem(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return inventory.getItem(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return resource.isEmpty() ? 64 : Math.min(64, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return true;
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, size());
        if (resource.isEmpty() || amount <= 0) return 0;
        ItemStack existing = inventory.getItem(index);
        int limit = getCapacityAsInt(index, resource);
        if (existing.isEmpty()) {
            int inserted = Math.min(amount, limit);
            journals.get(index).updateSnapshots(transaction);
            inventory.setItem(index, resource.toStack(inserted));
            return inserted;
        }
        if (!ItemResource.of(existing).equals(resource)) return 0;
        int inserted = Math.min(amount, Math.max(0, limit - existing.getCount()));
        if (inserted > 0) {
            journals.get(index).updateSnapshots(transaction);
            ItemStack next = existing.copy();
            next.grow(inserted);
            inventory.setItem(index, next);
        }
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, size());
        if (resource.isEmpty() || amount <= 0) return 0;
        ItemStack existing = inventory.getItem(index);
        if (existing.isEmpty() || !ItemResource.of(existing).equals(resource)) return 0;
        int extracted = Math.min(amount, existing.getCount());
        if (extracted > 0) {
            journals.get(index).updateSnapshots(transaction);
            ItemStack next = existing.copy();
            next.shrink(extracted);
            inventory.setItem(index, next.isEmpty() ? ItemStack.EMPTY : next);
        }
        return extracted;
    }
}
