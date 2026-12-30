package com.direwolf20.justdirethings.client;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Client-only sound handling for the paradox machine. */
public final class ParadoxSounds {
    private ParadoxSounds() {
    }

    public static void stopAmbient() {
        Minecraft.getInstance().getSoundManager().stop(SoundEvents.PORTAL_AMBIENT.location(), SoundSource.BLOCKS);
    }
}
