package com.direwolf20.justdirethings.common.fluids.xpfluid;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class XPFluid extends BaseFlowingFluid {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.XP_FLUID_TYPE)
            .bucket("xp_fluid_bucket").block(JDTRegistration.XP_FLUID_BLOCK);

    public XPFluid() {
        super(PROPERTIES);
    }

}
