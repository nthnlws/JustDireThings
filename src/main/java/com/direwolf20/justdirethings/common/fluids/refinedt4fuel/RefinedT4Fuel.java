package com.direwolf20.justdirethings.common.fluids.refinedt4fuel;

import com.direwolf20.justdirethings.common.fluids.basefluids.RefinedFuel;
import com.direwolf20.justdirethings.setup.Config;
import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class RefinedT4Fuel extends BaseFlowingFluid implements RefinedFuel {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.REFINED_T4_FLUID_TYPE)
            .bucket("unrefined_t4_fluid_bucket").block(JDTRegistration.REFINED_T4_FLUID_BLOCK);

    public RefinedT4Fuel() {
        super(PROPERTIES);
    }

    @Override
    public int fePerMb() {
        return Config.FUEL_TIER4_FE_PER_MB.get();
    }

}
