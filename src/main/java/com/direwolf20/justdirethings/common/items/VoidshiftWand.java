package com.direwolf20.justdirethings.common.items;

import net.minecraft.world.item.Item;
import com.direwolf20.justdirethings.common.items.interfaces.*;

public class VoidshiftWand extends BaseToggleableTool implements PoweredItem, LeftClickableTool {
    public VoidshiftWand(Item.Properties pProperties) {
        super(pProperties);
        registerAbility(Ability.AIRBURST, new AbilityParams(1, 4, 1, 4));
        registerAbility(Ability.VOIDSHIFT, new AbilityParams(1, 30, 1, 30));
    }
}
