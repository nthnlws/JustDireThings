package com.direwolf20.justdirethings.common.fluids.unstableportalfluid;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class UnstablePortalFluid extends BaseFlowingFluid {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.UNSTABLE_PORTAL_FLUID_TYPE)
            .bucket("unstable_portal_fluid_bucket").block(JDTRegistration.UNSTABLE_PORTAL_FLUID_BLOCK);

    public UnstablePortalFluid() {
        super(PROPERTIES);
    }

}
