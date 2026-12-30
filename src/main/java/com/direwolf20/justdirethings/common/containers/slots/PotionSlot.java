package com.direwolf20.justdirethings.common.containers.slots;

import net.minecraft.world.item.ItemStack;
import com.direwolf20.justdirethings.compat.transfer.IndexModifier;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.item.ResourceHandlerSlot;

public class PotionSlot extends ResourceHandlerSlot {
    private final int slotIndex;

    public PotionSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> slotModifier, int index, int xPosition, int yPosition) {
        super(handler, slotModifier, index, xPosition, yPosition);
        this.slotIndex = index;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return getResourceHandler().isValid(slotIndex, ItemResource.of(stack));
    }
}
