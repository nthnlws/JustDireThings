package com.direwolf20.justdirethings.common.fluids.polymorphicfluid;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class PolymorphicFluid extends BaseFlowingFluid {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.POLYMORPHIC_FLUID_TYPE)
            .bucket("polymorphic_fluid_bucket").block(JDTRegistration.POLYMORPHIC_FLUID_BLOCK);

    public PolymorphicFluid() {
        super(PROPERTIES);
    }

}
