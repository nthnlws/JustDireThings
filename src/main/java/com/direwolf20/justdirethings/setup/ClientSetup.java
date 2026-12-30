package com.direwolf20.justdirethings.setup;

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
import com.direwolf20.justdirethings.client.overlays.AbilityCooldownOverlay;
import com.direwolf20.justdirethings.client.screens.*;
import com.direwolf20.justdirethings.common.network.PacketHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.Identifier;

public class ClientSetup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PacketHandler.registerClientNetworking();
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

        registerScreens();
        registerRenderers();
    }

    private static void registerScreens() {
        MenuScreens.register(JDTRegistration.FuelCanister_Container.get(), FuelCanisterScreen::new);
        MenuScreens.register(JDTRegistration.PocketGenerator_Container.get(), PocketGeneratorScreen::new);
        MenuScreens.register(JDTRegistration.Tool_Settings_Container.get(), ToolSettingScreen::new);
        MenuScreens.register(JDTRegistration.Item_Collector_Container.get(), ItemCollectorScreen::new);
        MenuScreens.register(JDTRegistration.BlockBreakerT1_Container.get(), BlockBreakerT1Screen::new);
        MenuScreens.register(JDTRegistration.BlockBreakerT2_Container.get(), BlockBreakerT2Screen::new);
        MenuScreens.register(JDTRegistration.BlockPlacerT1_Container.get(), BlockPlacerT1Screen::new);
        MenuScreens.register(JDTRegistration.BlockPlacerT2_Container.get(), BlockPlacerT2Screen::new);
        MenuScreens.register(JDTRegistration.ClickerT1_Container.get(), ClickerT1Screen::new);
        MenuScreens.register(JDTRegistration.ClickerT2_Container.get(), ClickerT2Screen::new);
        MenuScreens.register(JDTRegistration.SensorT1_Container.get(), SensorT1Screen::new);
        MenuScreens.register(JDTRegistration.SensorT2_Container.get(), SensorT2Screen::new);
        MenuScreens.register(JDTRegistration.DropperT1_Container.get(), DropperT1Screen::new);
        MenuScreens.register(JDTRegistration.DropperT2_Container.get(), DropperT2Screen::new);
        MenuScreens.register(JDTRegistration.GeneratorT1_Container.get(), GeneratorT1Screen::new);
        MenuScreens.register(JDTRegistration.GeneratorFluidT1_Container.get(), GeneratorFluidT1Screen::new);
        MenuScreens.register(JDTRegistration.EnergyTransmitter_Container.get(), EnergyTransmitterScreen::new);
        MenuScreens.register(JDTRegistration.BlockSwapperT1_Container.get(), BlockSwapperT1Screen::new);
        MenuScreens.register(JDTRegistration.BlockSwapperT2_Container.get(), BlockSwapperT2Screen::new);
        MenuScreens.register(JDTRegistration.PlayerAccessor_Container.get(), PlayerAccessorScreen::new);
        MenuScreens.register(JDTRegistration.FluidPlacerT1_Container.get(), FluidPlacerT1Screen::new);
        MenuScreens.register(JDTRegistration.FluidPlacerT2_Container.get(), FluidPlacerT2Screen::new);
        MenuScreens.register(JDTRegistration.FluidCollectorT1_Container.get(), FluidCollectorT1Screen::new);
        MenuScreens.register(JDTRegistration.FluidCollectorT2_Container.get(), FluidCollectorT2Screen::new);
        MenuScreens.register(JDTRegistration.PotionCanister_Container.get(), PotionCanisterScreen::new);
        MenuScreens.register(JDTRegistration.ParadoxMachine_Container.get(), ParadoxMachineScreen::new);
        MenuScreens.register(JDTRegistration.InventoryHolder_Container.get(), InventoryHolderScreen::new);
        MenuScreens.register(JDTRegistration.Experience_Holder_Container.get(), ExperienceHolderScreen::new);
    }

    private static void registerRenderers() {
        BlockEntityRenderers.register(JDTRegistration.GooBlockBE_Tier1.get(), GooBlockRender_Tier1::new);
        BlockEntityRenderers.register(JDTRegistration.GooBlockBE_Tier2.get(), GooBlockRender_Tier2::new);
        BlockEntityRenderers.register(JDTRegistration.GooBlockBE_Tier3.get(), GooBlockRender_Tier3::new);
        BlockEntityRenderers.register(JDTRegistration.GooBlockBE_Tier4.get(), GooBlockRender_Tier4::new);
        BlockEntityRenderers.register(JDTRegistration.ItemCollectorBE.get(), ItemCollectorRenderer::new);
        BlockEntityRenderers.register(JDTRegistration.BlockBreakerT2BE.get(), BlockBreakerT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.BlockPlacerT2BE.get(), BlockPlacerT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.ClickerT2BE.get(), ClickerT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.SensorT2BE.get(), SensorT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.DropperT2BE.get(), DropperT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.EnergyTransmitterBE.get(), EnergyTransmitterRenderer::new);
        BlockEntityRenderers.register(JDTRegistration.BlockSwapperT2BE.get(), BlockSwapperT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.EclipseGateBE.get(), EclipseGateRenderer::new);
        BlockEntityRenderers.register(JDTRegistration.FluidPlacerT2BE.get(), FluidPlacerT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.FluidCollectorT2BE.get(), FluidCollectorT2BER::new);
        BlockEntityRenderers.register(JDTRegistration.ParadoxMachineBE.get(), ParadoxMachineBER::new);
        BlockEntityRenderers.register(JDTRegistration.InventoryHolderBE.get(), InventoryHolderBER::new);
        BlockEntityRenderers.register(JDTRegistration.ExperienceHolderBE.get(), ExperienceHolderBER::new);

        EntityRenderers.register(JDTRegistration.CreatureCatcherEntity.get(), CreatureCatcherEntityRender::new);
        EntityRenderers.register(JDTRegistration.PortalEntity.get(), PortalEntityRender::new);
        EntityRenderers.register(JDTRegistration.PortalProjectile.get(), PortalProjectileRender::new);
        EntityRenderers.register(JDTRegistration.DecoyEntity.get(), DecoyEntityRender::new);
        EntityRenderers.register(JDTRegistration.JustDireArrow.get(), JustDireArrowRenderer::new);
        EntityRenderers.register(JDTRegistration.JustDireAreaEffectCloud.get(), NoopRenderer::new);
        EntityRenderers.register(JDTRegistration.TimeWandEntity.get(), TimeWandEntityRender::new);
        EntityRenderers.register(JDTRegistration.ParadoxEntity.get(), ParadoxEntityRender::new);
    }
}
