package com.direwolf20.justdirethings.compat.common;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class TooltipHelper {
    private TooltipHelper() {
    }

    @Nullable
    public static Level level(Item.TooltipContext context) {
        return null;
    }
}
