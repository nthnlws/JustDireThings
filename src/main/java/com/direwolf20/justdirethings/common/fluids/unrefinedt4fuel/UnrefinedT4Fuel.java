package com.direwolf20.justdirethings.common.fluids.unrefinedt4fuel;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class UnrefinedT4Fuel extends BaseFlowingFluid {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.UNREFINED_T4_FLUID_TYPE)
            .bucket("unrefined_t4_fluid_bucket").block(JDTRegistration.UNREFINED_T4_FLUID_BLOCK);

    public UnrefinedT4Fuel() {
        super(PROPERTIES);
    }

}
