package com.direwolf20.justdirethings.common.capabilities;

import com.direwolf20.justdirethings.common.fluids.basefluids.RefinedFuel;
import com.direwolf20.justdirethings.compat.capabilities.Capabilities;
import com.direwolf20.justdirethings.compat.transfer.ResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.fluid.FluidResource;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.compat.transfer.item.ItemStacksResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.transaction.Transaction;

public class GeneratorFluidItemHandler extends ItemStacksResourceHandler {
    public GeneratorFluidItemHandler() {
        super(1);
    }

    public GeneratorFluidItemHandler(int size) {
        super(size);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        if (resource.isEmpty()) return false;
        ResourceHandler<FluidResource> fluidHandler = ItemAccess.forStack(resource.toStack()).getCapability(Capabilities.Fluid.ITEM);
        if (fluidHandler == null) return false;
        try (Transaction tx = Transaction.openRoot()) {
            for (int i = 0; i < fluidHandler.size(); i++) {
                FluidResource fluidResource = fluidHandler.getResource(i);
                if (fluidResource.isEmpty()) continue;
                int extracted = fluidHandler.extract(i, fluidResource, 1000, tx);
                if (extracted > 0 && fluidResource.getFluid() instanceof RefinedFuel)
                    return true;
            }
        }
        return false;
    }
}
