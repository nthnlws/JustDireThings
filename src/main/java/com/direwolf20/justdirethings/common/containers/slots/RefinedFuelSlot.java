package com.direwolf20.justdirethings.common.containers.slots;

import com.direwolf20.justdirethings.common.fluids.basefluids.RefinedFuel;
import net.minecraft.world.item.ItemStack;
import com.direwolf20.justdirethings.compat.capabilities.Capabilities;
import com.direwolf20.justdirethings.compat.transfer.IndexModifier;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.fluid.FluidResource;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.item.ResourceHandlerSlot;
import com.direwolf20.justdirethings.compat.transfer.transaction.Transaction;

public class RefinedFuelSlot extends ResourceHandlerSlot {
    public RefinedFuelSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> slotModifier, int index, int xPosition, int yPosition) {
        super(handler, slotModifier, index, xPosition, yPosition);
    }

    @Override
    public boolean mayPlace(ItemStack itemStack) {
        if (itemStack.isEmpty())
            return false;
        ResourceHandler<FluidResource> fluidHandler = ItemAccess.forStack(itemStack).getCapability(Capabilities.Fluid.ITEM);
        if (fluidHandler == null)
            return false;
        try (Transaction tx = Transaction.openRoot()) {
            for (int i = 0; i < fluidHandler.size(); i++) {
                FluidResource r = fluidHandler.getResource(i);
                if (r.isEmpty()) continue;
                int extracted = fluidHandler.extract(i, r, 1000, tx);
                if (extracted > 0 && r.getFluid() instanceof RefinedFuel) {
                    return true;
                }
            }
        }
        return false;
    }
}
