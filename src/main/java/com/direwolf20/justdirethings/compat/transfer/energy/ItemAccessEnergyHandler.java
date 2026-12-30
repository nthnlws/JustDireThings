package com.direwolf20.justdirethings.compat.transfer.energy;

import com.direwolf20.justdirethings.compat.transfer.TransferPreconditions;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;

public class ItemAccessEnergyHandler implements EnergyHandler {
    protected final ItemAccess itemAccess;
    protected final DataComponentType<Integer> componentType;
    protected final int capacity;
    protected final int maxInsert;
    protected final int maxExtract;
    protected final Item validItem;

    public ItemAccessEnergyHandler(ItemAccess itemAccess, DataComponentType<Integer> componentType, int capacity) {
        this(itemAccess, componentType, capacity, capacity, capacity);
    }

    public ItemAccessEnergyHandler(ItemAccess itemAccess, DataComponentType<Integer> componentType, int capacity, int maxInsert, int maxExtract) {
        this.itemAccess = itemAccess;
        this.componentType = componentType;
        this.capacity = capacity;
        this.maxInsert = maxInsert;
        this.maxExtract = maxExtract;
        this.validItem = itemAccess.getResource().getItem();
    }

    protected int getAmountFrom(ItemResource resource) {
        Integer value = resource.get(componentType);
        return value == null ? 0 : Math.max(0, Math.min(capacity, value));
    }

    protected ItemResource update(ItemResource resource, int amount) {
        if (resource.isEmpty()) return ItemResource.EMPTY;
        return resource.with(componentType, Math.max(0, Math.min(capacity, amount)));
    }

    @Override
    public long getAmountAsLong() {
        int accessAmount = itemAccess.getAmount();
        if (accessAmount <= 0) return 0;
        ItemResource resource = itemAccess.getResource();
        if (!resource.is(validItem)) return 0;
        return (long) getAmountFrom(resource) * accessAmount;
    }

    @Override
    public long getCapacityAsLong() {
        int accessAmount = itemAccess.getAmount();
        if (accessAmount <= 0) return 0;
        ItemResource resource = itemAccess.getResource();
        if (!resource.is(validItem)) return 0;
        return (long) capacity * accessAmount;
    }

    @Override
    public int insert(int maxAmount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(maxAmount);
        if (maxInsert <= 0 || maxAmount == 0) return 0;
        int accessAmount = itemAccess.getAmount();
        if (accessAmount <= 0) return 0;
        ItemResource accessResource = itemAccess.getResource();
        if (!accessResource.is(validItem)) return 0;
        int amountPerItem = Math.min(maxAmount, maxInsert) / accessAmount;
        if (amountPerItem <= 0) return 0;
        int current = getAmountFrom(accessResource);
        int insertedPerItem = Math.min(amountPerItem, capacity - current);
        if (insertedPerItem <= 0) return 0;
        ItemResource updated = update(accessResource, current + insertedPerItem);
        return insertedPerItem * itemAccess.exchange(updated, accessAmount, transaction);
    }

    @Override
    public int extract(int maxAmount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(maxAmount);
        if (maxExtract <= 0 || maxAmount == 0) return 0;
        int accessAmount = itemAccess.getAmount();
        if (accessAmount <= 0) return 0;
        ItemResource accessResource = itemAccess.getResource();
        if (!accessResource.is(validItem)) return 0;
        int amountPerItem = Math.min(maxAmount, maxExtract) / accessAmount;
        if (amountPerItem <= 0) return 0;
        int current = getAmountFrom(accessResource);
        int extractedPerItem = Math.min(amountPerItem, current);
        if (extractedPerItem <= 0) return 0;
        ItemResource updated = update(accessResource, current - extractedPerItem);
        return extractedPerItem * itemAccess.exchange(updated, accessAmount, transaction);
    }
}
