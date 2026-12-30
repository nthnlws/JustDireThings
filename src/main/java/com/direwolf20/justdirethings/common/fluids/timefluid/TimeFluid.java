package com.direwolf20.justdirethings.common.fluids.timefluid;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class TimeFluid extends BaseFlowingFluid {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.TIME_FLUID_TYPE)
            .bucket("time_fluid_bucket").block(JDTRegistration.TIME_FLUID_BLOCK);

    public TimeFluid() {
        super(PROPERTIES);
    }

}
