package com.direwolf20.justdirethings.compat.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.Optional;

/** Replacement for the removed {@code EntityType.byString}. */
public final class EntityLookup {
    private EntityLookup() {
    }

    public static Optional<EntityType<?>> byString(String id) {
        Identifier identifier = Identifier.tryParse(id);
        return identifier == null ? Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(identifier);
    }
}
