package com.direwolf20.justdirethings.common.containers.slots;

import net.minecraft.world.entity.player.Player;
import com.direwolf20.justdirethings.compat.transfer.IndexModifier;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.item.ResourceHandlerSlot;

public class FilterBasicSlot extends ResourceHandlerSlot {
    public FilterBasicSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> slotModifier, int index, int xPosition, int yPosition) {
        super(handler, slotModifier, index, xPosition, yPosition);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean mayPickup(Player player) {
        return false;
    }
}
