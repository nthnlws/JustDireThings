package com.direwolf20.justdirethings.setup;

import com.direwolf20.justdirethings.common.events.FuelSync;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import com.direwolf20.justdirethings.compat.common.ItemHooks;
import net.minecraft.world.InteractionResult;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import com.direwolf20.justdirethings.common.events.BlockEvents;
import com.direwolf20.justdirethings.common.events.EntityEvents;
import com.direwolf20.justdirethings.common.events.LivingEntityEvents;
import com.direwolf20.justdirethings.common.events.PlayerEvents;
import com.direwolf20.justdirethings.compat.registries.DeferredHolder;
import com.direwolf20.justdirethings.compat.registries.DeferredRegister;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import static com.direwolf20.justdirethings.JustDireThings.MODID;

public class ModSetup {
    public static void init() {
        BlockEvents.register();
        RecipeSynchronization.synchronizeRecipeSerializer(JDTRegistration.GOO_SPREAD_RECIPE_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(JDTRegistration.FLUID_DROP_RECIPE_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(JDTRegistration.ABILITY_RECIPE_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(JDTRegistration.PAXEL_RECIPE_SERIALIZER.get());
        FuelSync.register();
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            return stack.getItem() instanceof ItemHooks hooks && hooks.onLeftClickEntity(stack, player, entity)
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        });
        EntityEvents.register();
        LivingEntityEvents.register();
        PlayerEvents.register();
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_JUSTDIRETHINGS = CREATIVE_MODE_TABS.register(MODID, () -> FabricCreativeModeTab.builder()
            .title(Component.literal("Just Dire Things"))
            .icon(() -> new ItemStack(JDTRegistration.Fuel_Canister.get()))
            .displayItems((parameters, output) -> {
                JDTRegistration.ITEMS.getEntries().forEach(e -> {
                    Item item = e.get();
                    output.accept(item);
                });
                JDTRegistration.BUCKET_ITEMS.getEntries().forEach(e -> {
                    Item item = e.get();
                    output.accept(item);
                });
                JDTRegistration.TOOLS.getEntries().forEach(e -> {
                    Item item = e.get();
                    output.accept(item);
                });
                JDTRegistration.BOWS.getEntries().forEach(e -> {
                    Item item = e.get();
                    output.accept(item);
                });
                JDTRegistration.ARMORS.getEntries().forEach(e -> {
                    Item item = e.get();
                    output.accept(item);
                });
                JDTRegistration.UPGRADES.getEntries().forEach(e -> {
                    Item item = e.get();
                    output.accept(item);
                });
            }).build());
}
