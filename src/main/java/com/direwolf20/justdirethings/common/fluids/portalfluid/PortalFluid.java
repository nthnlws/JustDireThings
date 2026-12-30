package com.direwolf20.justdirethings.common.fluids.portalfluid;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class PortalFluid extends BaseFlowingFluid {
    public static final BaseFlowingFluid.Properties PROPERTIES = new BaseFlowingFluid.Properties(JDTRegistration.PORTAL_FLUID_TYPE)
            .bucket("portal_fluid_bucket").block(JDTRegistration.PORTAL_FLUID_BLOCK);

    public PortalFluid() {
        super(PROPERTIES);
    }

}
