package com.direwolf20.justdirethings.compat.transfer.item;

import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.TransferPreconditions;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;

public class ItemAccessItemHandler implements ResourceHandler<ItemResource> {
    protected final ItemAccess itemAccess;
    protected final DataComponentType<ItemContainerContents> componentType;
    protected final int size;

    public ItemAccessItemHandler(ItemAccess itemAccess, DataComponentType<ItemContainerContents> componentType, int size) {
        this.itemAccess = itemAccess;
        this.componentType = componentType;
        this.size = size;
    }

    protected ItemContainerContents getContents() {
        ItemResource res = itemAccess.getResource();
        if (res.isEmpty()) return ItemContainerContents.EMPTY;
        ItemContainerContents c = res.get(componentType);
        return c == null ? ItemContainerContents.EMPTY : c;
    }

    protected net.minecraft.core.NonNullList<ItemStack> toMutableList() {
        ItemContainerContents contents = getContents();
        net.minecraft.core.NonNullList<ItemStack> list = net.minecraft.core.NonNullList.withSize(size, ItemStack.EMPTY);
        contents.copyInto(list);
        return list;
    }

    protected boolean saveContents(List<ItemStack> list, TransactionContext transaction) {
        ItemResource current = itemAccess.getResource();
        int count = itemAccess.getAmount();
        if (current.isEmpty() || count <= 0) return false;
        ItemResource updated = current.with(componentType, ItemContainerContents.fromItems(list));
        return itemAccess.exchange(updated, count, transaction) > 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public ItemResource getResource(int index) {
        TransferPreconditions.checkIndex(index, size);
        return ItemResource.of(toMutableList().get(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        TransferPreconditions.checkIndex(index, size);
        return toMutableList().get(index).getCount();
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
        TransferPreconditions.checkIndex(index, size);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0 || !isValid(index, resource)) return 0;
        List<ItemStack> list = toMutableList();
        ItemStack existing = list.get(index);
        int limit = getCapacityAsInt(index, resource);
        int inserted;
        if (existing.isEmpty()) {
            inserted = Math.min(amount, limit);
            if (inserted <= 0) return 0;
            list.set(index, resource.toStack(inserted));
        } else if (ItemResource.of(existing).equals(resource)) {
            inserted = Math.min(amount, Math.max(0, limit - existing.getCount()));
            if (inserted <= 0) return 0;
            existing.grow(inserted);
        } else {
            return 0;
        }
        return saveContents(list, transaction) ? inserted : 0;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, size);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0) return 0;
        List<ItemStack> list = toMutableList();
        ItemStack existing = list.get(index);
        if (existing.isEmpty() || !ItemResource.of(existing).equals(resource)) return 0;
        int extracted = Math.min(amount, existing.getCount());
        if (extracted <= 0) return 0;
        existing.shrink(extracted);
        list.set(index, existing.isEmpty() ? ItemStack.EMPTY : existing);
        return saveContents(list, transaction) ? extracted : 0;
    }
}
