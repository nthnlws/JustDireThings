package com.direwolf20.justdirethings.common.fluids.unrefinedt3fuel;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class UnrefinedT3Fuel extends BaseFlowingFluid {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.UNREFINED_T3_FLUID_TYPE)
            .bucket("unrefined_t3_fluid_bucket").block(JDTRegistration.UNREFINED_T3_FLUID_BLOCK);

    public UnrefinedT3Fuel() {
        super(PROPERTIES);
    }

}
