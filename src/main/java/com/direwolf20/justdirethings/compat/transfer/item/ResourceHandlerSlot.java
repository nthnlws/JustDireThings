package com.direwolf20.justdirethings.compat.transfer.item;

import com.direwolf20.justdirethings.compat.transfer.IndexModifier;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.transaction.Transaction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ResourceHandlerSlot extends Slot {
    private static final Container EMPTY_CONTAINER = new SimpleContainer(0);

    private final ResourceHandler<ItemResource> itemHandler;
    private final IndexModifier<ItemResource> slotModifier;
    private final int index;

    public ResourceHandlerSlot(ResourceHandler<ItemResource> itemHandler, IndexModifier<ItemResource> slotModifier, int index, int xPosition, int yPosition) {
        super(EMPTY_CONTAINER, index, xPosition, yPosition, Slot.Section.CONTAINER);
        this.itemHandler = itemHandler;
        this.slotModifier = slotModifier;
        this.index = index;
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        return itemHandler;
    }

    public ResourceHandler<ItemResource> getResourceHandler() {
        return itemHandler;
    }

    public int getSlotIndex() {
        return index;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return itemHandler.isValid(index, ItemResource.of(stack));
    }

    @Override
    public ItemStack getItem() {
        return ItemUtil.getStack(itemHandler, index);
    }

    @Override
    public void set(ItemStack stack) {
        slotModifier.set(index, ItemResource.of(stack), stack.getCount());
        setChanged();
    }

    @Override
    public void onQuickCraft(ItemStack oldStackIn, ItemStack newStackIn) {
    }

    @Override
    public int getMaxStackSize() {
        return itemHandler.getCapacityAsInt(index, ItemResource.EMPTY);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return Math.min(stack.getMaxStackSize(), itemHandler.getCapacityAsInt(index, ItemResource.of(stack)));
    }

    @Override
    public boolean mayPickup(Player playerIn) {
        ItemResource res = itemHandler.getResource(index);
        if (res.isEmpty()) return false;
        try (Transaction tx = Transaction.openRoot()) {
            return itemHandler.extract(index, res, 1, tx) > 0;
        }
    }

    @Override
    public ItemStack remove(int amount) {
        ItemResource res = itemHandler.getResource(index);
        if (res.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = itemHandler.extract(index, res, amount, tx);
            tx.commit();
            return extracted <= 0 ? ItemStack.EMPTY : res.toStack(extracted);
        }
    }
}
