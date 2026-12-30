package com.direwolf20.justdirethings.common.fluids.refinedt2fuel;

import com.direwolf20.justdirethings.common.fluids.basefluids.RefinedFuel;
import com.direwolf20.justdirethings.setup.Config;
import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.compat.fluids.BaseFlowingFluid;

public class RefinedT2Fuel extends BaseFlowingFluid implements RefinedFuel {
    public static final Properties PROPERTIES = new Properties(JDTRegistration.REFINED_T2_FLUID_TYPE)
            .bucket("unrefined_t2_fluid_bucket").block(JDTRegistration.REFINED_T2_FLUID_BLOCK);

    public RefinedT2Fuel() {
        super(PROPERTIES);
    }

    @Override
    public int fePerMb() {
        return Config.FUEL_TIER2_FE_PER_MB.get();
    }

}
