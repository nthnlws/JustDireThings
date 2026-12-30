package com.direwolf20.justdirethings.common.items.tools;

import net.minecraft.world.item.Item;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.tools.basetools.BaseBow;

public class FerricoreBow extends BaseBow {
    public FerricoreBow(Item.Properties pProperties) {
        super(pProperties);
        registerAbility(Ability.POTIONARROW);
    }
}
