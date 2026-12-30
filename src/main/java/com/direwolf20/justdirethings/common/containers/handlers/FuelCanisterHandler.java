package com.direwolf20.justdirethings.common.containers.handlers;

import com.direwolf20.justdirethings.compat.common.FuelHelper;
import com.direwolf20.justdirethings.common.items.FuelCanister;
import com.direwolf20.justdirethings.util.ModTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.item.ItemStacksResourceHandler;

public class FuelCanisterHandler extends ItemStacksResourceHandler {
    public ItemStack stack;
    private final Level level;
    private boolean consuming;

    public FuelCanisterHandler(int size, ItemStack itemStack, Level level) {
        super(size);
        this.stack = itemStack;
        this.level = level;
    }

    @Override
    protected void onContentsChanged(int slot, ItemStack previousContents) {
        // incrementFuel mutates the parent canister's data components directly, outside any journal.
        // This handler is only wired into the FuelCanisterContainer UI (1 slot, player-driven real
        // commits) — do not expose it via a capability or call into it mid-transaction, or the
        // parent-stack mutation will leak across rollbacks.
        if (consuming) return;
        ItemResource resource = getResource(slot);
        int amount = getAmountAsInt(slot);
        if (stack.isEmpty() || resource.isEmpty() || amount <= 0) return;
        ItemStack fuelStack = resource.toStack(amount);
        int consumed = FuelCanister.incrementFuel(stack, fuelStack, level);
        if (consumed <= 0) return;
        int remaining = amount - consumed;
        consuming = true;
        try {
            if (remaining <= 0) {
                set(slot, ItemResource.EMPTY, 0);
            } else {
                set(slot, resource, remaining);
            }
        } finally {
            consuming = false;
        }
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        if (resource.isEmpty()) return true;
        if (resource.getItem() instanceof FuelCanister) return false;
        ItemStack probe = resource.toStack();
        if (probe.is(ModTags.Items.FUEL_CANISTER_DENY)) return false;
        if (resource.getItem().getCraftingRemainder() != null) return false;
        return FuelHelper.isFuel(probe);
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return resource.isEmpty() ? Item.ABSOLUTE_MAX_STACK_SIZE
                : Math.min(resource.getMaxStackSize(), Item.ABSOLUTE_MAX_STACK_SIZE);
    }
}
