package com.direwolf20.justdirethings.compat.common;

import net.minecraft.world.item.Item;
import java.util.Map;
import com.direwolf20.justdirethings.common.items.FuelCanister;
import com.direwolf20.justdirethings.setup.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Replacement for the removed {@code FuelValues}. Vanilla burn times are now server side loot providers on the
 * {@code cooking_fuel} component.
 */
public final class FuelHelper {
    /** Set by the client so tooltips can resolve values through an integrated server. */
    public static Supplier<@Nullable ServerLevel> integratedServerLevel = () -> null;

    /** Burn times sent by the server, used when this side cannot resolve them itself. */
    public static volatile Map<Item, Integer> syncedBurnTimes = Map.of();

    private FuelHelper() {
    }

    /** Component for items with a fixed burn time. */
    public static CookingFuel constant(int burnTime) {
        return new CookingFuel(new ResolvableInt.Constant(burnTime), new ResolvableFloat.Constant(1.0F));
    }

    /** Whether the stack can be used as fuel. Safe on both sides. */
    public static boolean isFuel(ItemStack stack) {
        if (stack.getItem() instanceof FuelCanister) return canisterBurnTime(stack) > 0;
        return stack.has(DataComponents.COOKING_FUEL);
    }

    public static int canisterBurnTime(ItemStack stack) {
        int minimum = Config.FUEL_CANISTER_MINIMUM_TICKS_CONSUMED.get();
        return FuelCanister.getFuelLevel(stack) >= minimum ? minimum : 0;
    }

    /** Burn time in ticks, or 0 if it is not fuel (on a remote client, as sent by the server). */
    public static int burnTime(@Nullable Level level, ItemStack stack) {
        if (stack.getItem() instanceof FuelCanister) return canisterBurnTime(stack);
        CookingFuel fuel = stack.get(DataComponents.COOKING_FUEL);
        if (fuel == null) return 0;
        if (fuel.burnTime() instanceof ResolvableInt.Constant constant) return constant.value();
        ServerLevel server = level instanceof ServerLevel serverLevel ? serverLevel : integratedServerLevel.get();
        if (server == null) return syncedBurnTimes.getOrDefault(stack.getItem(), 0);
        LootContext context = new LootContext.Builder(new LootParams.Builder(server).create(LootContextParamSets.EMPTY))
                .create(Optional.empty());
        return fuel.burnTime().get(context, 0);
    }
}
