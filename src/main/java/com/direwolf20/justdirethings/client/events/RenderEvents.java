package com.direwolf20.justdirethings.client.events;

import com.direwolf20.justdirethings.setup.JDTRegistration;
import net.minecraft.world.entity.player.Player;

public class RenderEvents {
    public static boolean shouldSuppressBlockOverlay(Player player) {
        return player != null && player.getAttributeValue(JDTRegistration.PHASE.getDelegate()) > 0;
    }
}
