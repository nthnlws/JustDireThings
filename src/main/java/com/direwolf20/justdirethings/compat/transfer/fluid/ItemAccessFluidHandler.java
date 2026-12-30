package com.direwolf20.justdirethings.compat.transfer.fluid;

import com.direwolf20.justdirethings.compat.fluids.FluidStack;
import com.direwolf20.justdirethings.compat.fluids.SimpleFluidContent;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.TransferPreconditions;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.component.DataComponentType;

public class ItemAccessFluidHandler implements ResourceHandler<FluidResource> {
    protected final ItemAccess itemAccess;
    protected final DataComponentType<SimpleFluidContent> componentType;
    protected final int capacity;

    public ItemAccessFluidHandler(ItemAccess itemAccess, DataComponentType<SimpleFluidContent> componentType, int capacity) {
        this.itemAccess = itemAccess;
        this.componentType = componentType;
        this.capacity = capacity;
    }

    protected FluidStack getFluidStack() {
        ItemResource res = itemAccess.getResource();
        if (res.isEmpty()) return FluidStack.EMPTY;
        SimpleFluidContent content = res.get(componentType);
        return content == null ? FluidStack.EMPTY : content.copy();
    }

    protected boolean saveFluidStack(FluidStack stack, TransactionContext transaction) {
        ItemResource current = itemAccess.getResource();
        int count = itemAccess.getAmount();
        if (current.isEmpty() || count <= 0) return false;
        ItemResource updated = stack.isEmpty()
                ? current.without(componentType)
                : current.with(componentType, SimpleFluidContent.copyOf(stack));
        return itemAccess.exchange(updated, count, transaction) > 0;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        TransferPreconditions.checkIndex(index, 1);
        return FluidResource.of(getFluidStack());
    }

    @Override
    public long getAmountAsLong(int index) {
        TransferPreconditions.checkIndex(index, 1);
        return getFluidStack().getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        TransferPreconditions.checkIndex(index, 1);
        return capacity;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return true;
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, 1);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0 || !isValid(index, resource)) return 0;
        FluidStack existing = getFluidStack();
        int inserted;
        FluidStack next;
        if (existing.isEmpty()) {
            inserted = Math.min(amount, capacity);
            if (inserted <= 0) return 0;
            next = resource.toStack(inserted);
        } else if (FluidResource.of(existing).equals(resource)) {
            inserted = Math.min(amount, Math.max(0, capacity - existing.getAmount()));
            if (inserted <= 0) return 0;
            next = existing.copy();
            next.grow(inserted);
        } else {
            return 0;
        }
        return saveFluidStack(next, transaction) ? inserted : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkIndex(index, 1);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.isEmpty() || amount == 0) return 0;
        FluidStack existing = getFluidStack();
        if (existing.isEmpty() || !FluidResource.of(existing).equals(resource)) return 0;
        int extracted = Math.min(amount, existing.getAmount());
        if (extracted <= 0) return 0;
        FluidStack next = existing.copy();
        next.shrink(extracted);
        return saveFluidStack(next.isEmpty() ? FluidStack.EMPTY : next, transaction) ? extracted : 0;
    }
}
