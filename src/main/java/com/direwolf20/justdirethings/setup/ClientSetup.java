package com.direwolf20.justdirethings.setup;

import com.direwolf20.justdirethings.common.events.EntityEvents;
import com.direwolf20.justdirethings.client.jei.JEIRecipeSync;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import com.direwolf20.justdirethings.compat.common.FuelHelper;
import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.client.FluidModels;
import com.direwolf20.justdirethings.client.KeyBindings;
import com.direwolf20.justdirethings.client.blockentityrenders.*;
import com.direwolf20.justdirethings.client.blockentityrenders.gooblocks.GooBlockRender_Tier1;
import com.direwolf20.justdirethings.client.blockentityrenders.gooblocks.GooBlockRender_Tier2;
import com.direwolf20.justdirethings.client.blockentityrenders.gooblocks.GooBlockRender_Tier3;
import com.direwolf20.justdirethings.client.blockentityrenders.gooblocks.GooBlockRender_Tier4;
import com.direwolf20.justdirethings.client.entitymodels.PortalProjectileModel;
import com.direwolf20.justdirethings.client.entityrenders.*;
import com.direwolf20.justdirethings.client.events.EventKeyInput;
import com.direwolf20.justdirethings.client.events.PlayerEvents;
import com.direwolf20.justdirethings.client.itemcustomrenders.BucketFluidTintSource;
import com.direwolf20.justdirethings.client.itemcustomrenders.CreatureCatcherSpecialRenderer;
import com.direwolf20.justdirethings.client.itemcustomrenders.FluidCanisterFullnessProperty;
import com.direwolf20.justdirethings.client.itemcustomrenders.FluidCanisterTintSource;
import com.direwolf20.justdirethings.client.itemcustomrenders.PortalGunFullnessProperty;
import com.direwolf20.justdirethings.client.itemcustomrenders.PotionCanisterFullnessProperty;
import com.direwolf20.justdirethings.client.itemcustomrenders.PotionCanisterTintSource;
import com.direwolf20.justdirethings.client.itemcustomrenders.ToolEnabledProperty;
import com.direwolf20.justdirethings.client.fluid.RainbowFluidSpriteSource;
import com.direwolf20.justdirethings.client.overlays.AbilityCooldownOverlay;
import com.direwolf20.justdirethings.client.screens.*;
import com.direwolf20.justdirethings.common.network.PacketHandler;
import com.direwolf20.justdirethings.client.events.RenderHighlight;
import com.direwolf20.justdirethings.client.events.RenderLevelLast;
import com.direwolf20.justdirethings.compat.client.RenderLevelStageEvent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.Identifier;

public class ClientSetup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PacketHandler.registerClientNetworking();
        FuelHelper.integratedServerLevel = () -> {
            var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
            return server == null ? null : server.overworld();
        };
        KeyBindings.registerKeyMappings();
        EventKeyInput.register();
        PlayerEvents.register();
        FluidModels.register();
        com.direwolf20.justdirethings.client.particles.ParticleRenderDispatcher.registerProviders();

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(JustDireThings.MODID, "abilitycooldownoverlay"),
                AbilityCooldownOverlay.INSTANCE
        );

        ModelLayerRegistry.registerModelLayer(PortalProjectileModel.Portal_Projectile_Layer, PortalProjectileModel::createBodyLayer);

        ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) -> {
            JEIRecipeSync.CLIENT_RECIPES = recipes;
            EntityEvents.clearCache();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            JEIRecipeSync.CLIENT_RECIPES = null;
            FuelHelper.syncedBurnTimes = java.util.Map.of();
        });

        registerWorldRendering();
        registerItemModelTypes();
        registerScreens();
        registerRenderers();
    }

    private static void registerWorldRendering() {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            RenderLevelLast.renderWorldLastEvent(new RenderLevelStageEvent.AfterTranslucentBlocks(
                    context.poseStack(), context.submitNodeCollector()));

            var mc = net.minecraft.client.Minecraft.getInstance();
            if (!mc.gui.hud.isHidden() && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                RenderHighlight.renderExtraOutlines(context.poseStack(), context.submitNodeCollector(),
                        mc.gameRenderer.mainCamera().position(), hit.getBlockPos());
            }
        });
    }

    /** Fabric delays freezing the client registries until after mod init, so they are still writable here. */
    @SuppressWarnings("unchecked")
    private static <T> WritableRegistry<T> writable(Registry<T> registry) {
        return (WritableRegistry<T>) registry;
    }

    /** Custom types referenced by the item model and atlas JSON files. */
    private static void registerItemModelTypes() {
        register(BuiltInClientRegistries.SPRITE_SOURCE_TYPE, "rainbow_fluid", RainbowFluidSpriteSource.CODEC);
        register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, "tool_enabled", ToolEnabledProperty.MAP_CODEC);
        register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, "fluid_canister_fullness", FluidCanisterFullnessProperty.MAP_CODEC);
        register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, "potion_canister_fullness", PotionCanisterFullnessProperty.MAP_CODEC);
        register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, "portal_gun_fullness", PortalGunFullnessProperty.MAP_CODEC);
        register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, "creature_catcher", CreatureCatcherSpecialRenderer.Unbaked.MAP_CODEC);
        register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, "potion_canister", PotionCanisterTintSource.MAP_CODEC);
        register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, "fluid_canister", FluidCanisterTintSource.MAP_CODEC);
        register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, "bucket_fluid", BucketFluidTintSource.MAP_CODEC);
    }

    private static <T> void register(Registry<T> registry, String name, T value) {
        Registry.register(writable(registry), Identifier.fromNamespaceAndPath(JustDireThings.MODID, name), value);
    }

    private static void registerScreens() {
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.FuelCanister_Container.get(), FuelCanisterScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.PocketGenerator_Container.get(), PocketGeneratorScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.Tool_Settings_Container.get(), ToolSettingScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.Item_Collector_Container.get(), ItemCollectorScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.BlockBreakerT1_Container.get(), BlockBreakerT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.BlockBreakerT2_Container.get(), BlockBreakerT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.BlockPlacerT1_Container.get(), BlockPlacerT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.BlockPlacerT2_Container.get(), BlockPlacerT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.ClickerT1_Container.get(), ClickerT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.ClickerT2_Container.get(), ClickerT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.SensorT1_Container.get(), SensorT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.SensorT2_Container.get(), SensorT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.DropperT1_Container.get(), DropperT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.DropperT2_Container.get(), DropperT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.GeneratorT1_Container.get(), GeneratorT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.GeneratorFluidT1_Container.get(), GeneratorFluidT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.EnergyTransmitter_Container.get(), EnergyTransmitterScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.BlockSwapperT1_Container.get(), BlockSwapperT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.BlockSwapperT2_Container.get(), BlockSwapperT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.PlayerAccessor_Container.get(), PlayerAccessorScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.FluidPlacerT1_Container.get(), FluidPlacerT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.FluidPlacerT2_Container.get(), FluidPlacerT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.FluidCollectorT1_Container.get(), FluidCollectorT1Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.FluidCollectorT2_Container.get(), FluidCollectorT2Screen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.PotionCanister_Container.get(), PotionCanisterScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.ParadoxMachine_Container.get(), ParadoxMachineScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.InventoryHolder_Container.get(), InventoryHolderScreen::new);
        MenuScreens.register(writable(BuiltInClientRegistries.MENU_SCREEN), JDTRegistration.Experience_Holder_Container.get(), ExperienceHolderScreen::new);
    }

    private static void registerRenderers() {
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.GooBlockBE_Tier1.get(), GooBlockRender_Tier1::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.GooBlockBE_Tier2.get(), GooBlockRender_Tier2::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.GooBlockBE_Tier3.get(), GooBlockRender_Tier3::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.GooBlockBE_Tier4.get(), GooBlockRender_Tier4::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.ItemCollectorBE.get(), ItemCollectorRenderer::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.BlockBreakerT2BE.get(), BlockBreakerT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.BlockPlacerT2BE.get(), BlockPlacerT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.ClickerT2BE.get(), ClickerT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.SensorT2BE.get(), SensorT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.DropperT2BE.get(), DropperT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.EnergyTransmitterBE.get(), EnergyTransmitterRenderer::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.BlockSwapperT2BE.get(), BlockSwapperT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.EclipseGateBE.get(), EclipseGateRenderer::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.FluidPlacerT2BE.get(), FluidPlacerT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.FluidCollectorT2BE.get(), FluidCollectorT2BER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.ParadoxMachineBE.get(), ParadoxMachineBER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.InventoryHolderBE.get(), InventoryHolderBER::new);
        BlockEntityRenderers.register(writable(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER), JDTRegistration.ExperienceHolderBE.get(), ExperienceHolderBER::new);

        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.CreatureCatcherEntity.get(), CreatureCatcherEntityRender::new);
        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.PortalEntity.get(), PortalEntityRender::new);
        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.PortalProjectile.get(), PortalProjectileRender::new);
        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.DecoyEntity.get(), DecoyEntityRender::new);
        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.JustDireArrow.get(), JustDireArrowRenderer::new);
        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.JustDireAreaEffectCloud.get(), NoopRenderer::new);
        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.TimeWandEntity.get(), TimeWandEntityRender::new);
        EntityRenderers.register(writable(BuiltInClientRegistries.ENTITY_RENDERER), JDTRegistration.ParadoxEntity.get(), ParadoxEntityRender::new);
    }
}
