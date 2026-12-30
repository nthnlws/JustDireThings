package com.direwolf20.justdirethings.common.fluids.unrefinedt2fuel;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class UnrefinedT2Fuel extends BaseFlowingFluid {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.UNREFINED_T2_FLUID_TYPE)
            .bucket("unrefined_t2_fluid_bucket").block(JDTRegistration.UNREFINED_T2_FLUID_BLOCK);

    public UnrefinedT2Fuel() {
        super(PROPERTIES);
    }

}
