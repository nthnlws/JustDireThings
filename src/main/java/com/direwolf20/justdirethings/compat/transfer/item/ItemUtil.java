package com.direwolf20.justdirethings.compat.transfer.item;

import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandlerUtil;
import com.direwolf20.justdirethings.compat.transfer.transaction.Transaction;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ItemUtil {
    private ItemUtil() {
    }

    public static ItemStack insertItemReturnRemaining(ResourceHandler<ItemResource> handler, ItemStack stack, boolean simulate, @Nullable TransactionContext parent) {
        if (handler == null || stack.isEmpty()) return stack;
        ItemResource resource = ItemResource.of(stack);
        try (Transaction tx = Transaction.open(parent)) {
            int inserted = ResourceHandlerUtil.insertStacking(handler, resource, stack.getCount(), tx);
            if (!simulate) {
                tx.commit();
            }
            if (inserted >= stack.getCount()) return ItemStack.EMPTY;
            ItemStack remainder = stack.copy();
            remainder.shrink(inserted);
            return remainder;
        }
    }

    public static ItemStack getStack(ResourceHandler<ItemResource> handler, int index) {
        int amount = handler.getAmountAsInt(index);
        if (amount <= 0) return ItemStack.EMPTY;
        return handler.getResource(index).toStack(amount);
    }
}
