package com.direwolf20.justdirethings.common.fluids.refinedt3fuel;

import com.direwolf20.justdirethings.common.fluids.basefluids.RefinedFuel;
import com.direwolf20.justdirethings.setup.Config;
import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class RefinedT3Fuel extends BaseFlowingFluid implements RefinedFuel {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.REFINED_T3_FLUID_TYPE)
            .bucket("unrefined_t3_fluid_bucket").block(JDTRegistration.REFINED_T3_FLUID_BLOCK);

    public RefinedT3Fuel() {
        super(PROPERTIES);
    }

    @Override
    public int fePerMb() {
        return Config.FUEL_TIER3_FE_PER_MB.get();
    }

}
