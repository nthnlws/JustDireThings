package com.direwolf20.justdirethings.compat.transfer.access;

import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.transaction.SnapshotJournal;
import com.direwolf20.justdirethings.compat.transfer.transaction.TransactionContext;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class ItemAccess {
    public abstract ItemResource getResource();

    public abstract int getAmount();

    public abstract int insert(ItemResource resource, int amount, TransactionContext transaction);

    public abstract int extract(ItemResource resource, int amount, TransactionContext transaction);

    public int exchange(ItemResource newResource, int amount, TransactionContext transaction) {
        ItemResource current = getResource();
        if (current.isEmpty() || amount <= 0) return 0;
        int actual = Math.min(amount, getAmount());
        if (actual <= 0) return 0;
        int extracted = extract(current, actual, transaction);
        if (extracted <= 0) return 0;
        int inserted = insert(newResource, extracted, transaction);
        return inserted;
    }

    @Nullable
    public <T> T getCapability(Object capability) {
        return com.direwolf20.justdirethings.compat.capabilities.Capabilities.lookupItemAccess(capability, this);
    }

    public static ItemAccess forStack(ItemStack stack) {
        return new MutableItemAccess(
                () -> stack.copy(),
                updated -> {
                    // Best-effort in-place sync for standalone stacks when components change
                    if (!stack.isEmpty() && !updated.isEmpty() && stack.is(updated.getItem())) {
                        stack.applyComponents(updated.getComponentsPatch());
                    }
                    stack.setCount(updated.getCount());
                }
        );
    }

    public static ItemAccess forPlayerInteraction(Player player, InteractionHand hand) {
        return new MutableItemAccess(
                () -> player.getItemInHand(hand),
                updated -> player.setItemInHand(hand, updated)
        );
    }

    public static ItemAccess forHandlerIndex(ResourceHandler<ItemResource> handler, int index) {
        return new HandlerIndexItemAccess(handler, index);
    }

    private static class MutableItemAccess extends ItemAccess {
        private final Supplier<ItemStack> getter;
        private final Consumer<ItemStack> setter;
        private final SnapshotJournal<ItemStack> journal = new SnapshotJournal<>() {
            @Override
            protected ItemStack createSnapshot() {
                return getter.get().copy();
            }

            @Override
            protected void revertToSnapshot(ItemStack snapshot) {
                setter.accept(snapshot.copy());
            }
        };

        MutableItemAccess(Supplier<ItemStack> getter, Consumer<ItemStack> setter) {
            this.getter = getter;
            this.setter = setter;
        }

        @Override
        public ItemResource getResource() {
            return ItemResource.of(getter.get());
        }

        @Override
        public int getAmount() {
            return getter.get().getCount();
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction) {
            if (resource.isEmpty() || amount <= 0) return 0;
            ItemStack current = getter.get();
            if (current.isEmpty()) {
                int toInsert = Math.min(amount, resource.getMaxStackSize());
                journal.updateSnapshots(transaction);
                setter.accept(resource.toStack(toInsert));
                return toInsert;
            }
            if (ItemResource.of(current).equals(resource)) {
                int max = current.getMaxStackSize();
                int toInsert = Math.min(amount, Math.max(0, max - current.getCount()));
                if (toInsert > 0) {
                    journal.updateSnapshots(transaction);
                    ItemStack next = current.copy();
                    next.grow(toInsert);
                    setter.accept(next);
                }
                return toInsert;
            }
            return 0;
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction) {
            if (resource.isEmpty() || amount <= 0) return 0;
            ItemStack current = getter.get();
            if (current.isEmpty() || !ItemResource.of(current).equals(resource)) return 0;
            int toExtract = Math.min(amount, current.getCount());
            journal.updateSnapshots(transaction);
            ItemStack next = current.copy();
            next.shrink(toExtract);
            setter.accept(next.isEmpty() ? ItemStack.EMPTY : next);
            return toExtract;
        }

        @Override
        public int exchange(ItemResource newResource, int amount, TransactionContext transaction) {
            ItemStack current = getter.get();
            if (current.isEmpty() || amount <= 0) return 0;
            int actual = Math.min(amount, current.getCount());
            journal.updateSnapshots(transaction);
            setter.accept(newResource.isEmpty() ? ItemStack.EMPTY : newResource.toStack(actual));
            return actual;
        }
    }

    private static class HandlerIndexItemAccess extends ItemAccess {
        private final ResourceHandler<ItemResource> handler;
        private final int index;

        HandlerIndexItemAccess(ResourceHandler<ItemResource> handler, int index) {
            this.handler = handler;
            this.index = index;
        }

        @Override
        public ItemResource getResource() {
            return handler.getResource(index);
        }

        @Override
        public int getAmount() {
            return handler.getAmountAsInt(index);
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction) {
            return handler.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction) {
            return handler.extract(index, resource, amount, transaction);
        }
    }
}
