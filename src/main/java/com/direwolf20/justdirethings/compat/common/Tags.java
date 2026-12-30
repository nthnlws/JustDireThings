package com.direwolf20.justdirethings.compat.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public final class Tags {
    private Tags() {
    }

    public static final class Blocks {
        public static final TagKey<Block> BUDDING_BLOCKS = tag("budding_blocks");
        public static final TagKey<Block> BUDS = tag("buds");
        public static final TagKey<Block> CLUSTERS = tag("clusters");
        public static final TagKey<Block> ORES = tag("ores");
        public static final TagKey<Block> RELOCATION_NOT_SUPPORTED = tag("relocation_not_supported");
        public static final TagKey<Block> STORAGE_BLOCKS = tag("storage_blocks");

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", name));
        }
    }

    public static final class Items {
        public static final TagKey<Item> DUSTS_REDSTONE = tag("dusts/redstone");
        public static final TagKey<Item> GEMS = tag("gems");
        public static final TagKey<Item> INGOTS = tag("ingots");
        public static final TagKey<Item> RAW_MATERIALS = tag("raw_materials");
        public static final TagKey<Item> STORAGE_BLOCKS = tag("storage_blocks");
        public static final TagKey<Item> TOOLS_WRENCH = tag("tools/wrench");

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", name));
        }
    }

    public static final class Fluids {
        public static final TagKey<Fluid> EXPERIENCE = TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath("c", "experience"));
    }

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> CAPTURING_NOT_SUPPORTED = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("c", "capturing_not_supported"));
        public static final TagKey<EntityType<?>> TELEPORTING_NOT_SUPPORTED = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("c", "teleporting_not_supported"));
    }
}
