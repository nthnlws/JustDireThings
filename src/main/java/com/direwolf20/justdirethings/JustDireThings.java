package com.direwolf20.justdirethings;

import com.direwolf20.justdirethings.common.blockentities.*;
import com.direwolf20.justdirethings.common.blockentities.basebe.BaseMachineBE;
import com.direwolf20.justdirethings.common.blockentities.basebe.FluidMachineBE;
import com.direwolf20.justdirethings.common.blockentities.basebe.PoweredMachineBE;
import com.direwolf20.justdirethings.common.capabilities.EnergyStorageItemStackNoReceive;
import com.direwolf20.justdirethings.common.capabilities.FluidHandlerItemStack;
import com.direwolf20.justdirethings.common.containers.handlers.PotionCanisterHandler;
import com.direwolf20.justdirethings.common.entities.DecoyEntity;
import com.direwolf20.justdirethings.common.items.*;
import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.items.interfaces.PoweredItem;
import com.direwolf20.justdirethings.common.network.PacketHandler;
import com.direwolf20.justdirethings.compat.capabilities.Capabilities;
import com.direwolf20.justdirethings.compat.transfer.EmptyResourceHandler;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.energy.ItemAccessEnergyHandler;
import com.direwolf20.justdirethings.compat.transfer.fluid.FluidResource;
import com.direwolf20.justdirethings.compat.transfer.item.ItemAccessItemHandler;
import com.direwolf20.justdirethings.compat.transfer.item.ItemResource;
import com.direwolf20.justdirethings.setup.Config;
import com.direwolf20.justdirethings.setup.JDTRegistration;
import com.direwolf20.justdirethings.setup.ModSetup;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.slf4j.Logger;

public class JustDireThings implements ModInitializer {
    public static final String MODID = "justdirethings";
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        JDTRegistration.init();
        ModSetup.CREATIVE_MODE_TABS.registerAll();
        Config.register();
        registerEntityAttributes();
        registerCapabilities();
        PacketHandler.registerNetworking();
        ModSetup.init();
    }

    private void registerEntityAttributes() {
        FabricDefaultAttributeRegistry.register(JDTRegistration.DecoyEntity.get(),
                DecoyEntity.createAttributes());
        FabricDefaultAttributeRegistry.MODIFY.register(ctx ->
                ctx.modify(net.minecraft.world.entity.EntityTypes.PLAYER, (type, builder) -> builder.add(JDTRegistration.PHASE.getDelegate())));
    }

    private void registerCapabilities() {
        // Items
        Capabilities.registerItemItem((itemStack, context) -> new ItemAccessItemHandler(
                        context != null ? context : ItemAccess.forStack(itemStack),
                        JustDireDataComponents.ITEMSTACK_HANDLER.get(), 1),
                JDTRegistration.Pocket_Generator.get()
        );
        Capabilities.registerItemItem((itemStack, context) -> new ItemAccessItemHandler(
                        context != null ? context : ItemAccess.forStack(itemStack),
                        JustDireDataComponents.TOOL_CONTENTS.get(), 1),
                JDTRegistration.FerricoreBow.get()
        );
        Capabilities.registerItemItem((itemStack, context) -> new ItemAccessItemHandler(
                        context != null ? context : ItemAccess.forStack(itemStack),
                        JustDireDataComponents.TOOL_CONTENTS.get(), 2),
                JDTRegistration.BlazegoldBow.get()
        );
        Capabilities.registerItemItem((itemStack, context) -> new ItemAccessItemHandler(
                        context != null ? context : ItemAccess.forStack(itemStack),
                        JustDireDataComponents.TOOL_CONTENTS.get(), 3),
                JDTRegistration.CelestigemBow.get()
        );
        Capabilities.registerItemItem((itemStack, context) -> new ItemAccessItemHandler(
                        context != null ? context : ItemAccess.forStack(itemStack),
                        JustDireDataComponents.TOOL_CONTENTS.get(), 4),
                JDTRegistration.EclipseAlloyBow.get()
        );
        Capabilities.registerItemItem((itemStack, context) -> new PotionCanisterHandler(
                        context != null ? context : ItemAccess.forStack(itemStack),
                        JustDireDataComponents.TOOL_CONTENTS.get(), 1),
                JDTRegistration.PotionCanister.get()
        );
        Capabilities.registerEnergyItem((itemStack, access) -> {
                    int capacity = 1000000;
                    if (itemStack.getItem() instanceof PoweredItem poweredItem) {
                        capacity = poweredItem.getMaxEnergy();
                    }
                    return new EnergyStorageItemStackNoReceive(
                            access != null ? access : ItemAccess.forStack(itemStack),
                            capacity);
                },
                JDTRegistration.Pocket_Generator.get()
        );
        Capabilities.registerEnergyItem((itemStack, access) -> {
                    int capacity = 1000000;
                    if (itemStack.getItem() instanceof PoweredItem poweredItem) {
                        capacity = poweredItem.getMaxEnergy();
                    }
                    return new ItemAccessEnergyHandler(
                            access != null ? access : ItemAccess.forStack(itemStack),
                            JustDireDataComponents.FORGE_ENERGY.get(),
                            capacity);
                },
                JDTRegistration.CelestigemSword.get(),
                JDTRegistration.CelestigemPickaxe.get(),
                JDTRegistration.CelestigemAxe.get(),
                JDTRegistration.CelestigemShovel.get(),
                JDTRegistration.CelestigemHoe.get(),
                JDTRegistration.EclipseAlloySword.get(),
                JDTRegistration.EclipseAlloyPickaxe.get(),
                JDTRegistration.EclipseAlloyAxe.get(),
                JDTRegistration.EclipseAlloyShovel.get(),
                JDTRegistration.EclipseAlloyHoe.get(),
                JDTRegistration.CelestigemPaxel.get(),
                JDTRegistration.EclipseAlloyPaxel.get(),
                JDTRegistration.VoidshiftWand.get(),
                JDTRegistration.EclipsegateWand.get(),
                JDTRegistration.PortalGun.get(),
                JDTRegistration.PortalGunV2.get(),
                JDTRegistration.CelestigemBoots.get(),
                JDTRegistration.CelestigemLeggings.get(),
                JDTRegistration.CelestigemChestplate.get(),
                JDTRegistration.CelestigemHelmet.get(),
                JDTRegistration.EclipseAlloyBoots.get(),
                JDTRegistration.EclipseAlloyLeggings.get(),
                JDTRegistration.EclipseAlloyChestplate.get(),
                JDTRegistration.EclipseAlloyHelmet.get(),
                JDTRegistration.CelestigemBow.get(),
                JDTRegistration.EclipseAlloyBow.get(),
                JDTRegistration.TimeWand.get(),
                JDTRegistration.PolymorphicWandV2.get()
        );

        Capabilities.registerFluidItem((itemStack, access) -> {
                    ItemAccess ia = access != null ? access : ItemAccess.forStack(itemStack);
                    if (itemStack.getItem() instanceof PortalGunV2) {
                        return new FluidHandlerItemStack(ia, JustDireDataComponents.FLUID_CONTAINER.get(), PortalGunV2.maxMB) {
                            @Override
                            public boolean isFluidValid(FluidResource resource) {
                                return resource.is(JDTRegistration.PORTAL_FLUID_TYPE.get());
                            }
                        };
                    }
                    if (itemStack.getItem() instanceof TimeWand timeWand) {
                        return new FluidHandlerItemStack(ia, JustDireDataComponents.FLUID_CONTAINER.get(), timeWand.getMaxMB()) {
                            @Override
                            public boolean isFluidValid(FluidResource resource) {
                                return resource.is(JDTRegistration.TIME_FLUID_TYPE.get());
                            }
                        };
                    }
                    if (itemStack.getItem() instanceof PolymorphicWand polymorphicWand) {
                        return new FluidHandlerItemStack(ia, JustDireDataComponents.FLUID_CONTAINER.get(), polymorphicWand.getMaxMB()) {
                            @Override
                            public boolean isFluidValid(FluidResource resource) {
                                return resource.is(JDTRegistration.POLYMORPHIC_FLUID_TYPE.get());
                            }
                        };
                    }
                    if (itemStack.getItem() instanceof PolymorphicWandV2 polymorphicWandv2) {
                        return new FluidHandlerItemStack(ia, JustDireDataComponents.FLUID_CONTAINER.get(), polymorphicWandv2.getMaxMB()) {
                            @Override
                            public boolean isFluidValid(FluidResource resource) {
                                return resource.is(JDTRegistration.POLYMORPHIC_FLUID_TYPE.get());
                            }
                        };
                    }
                    if (itemStack.getItem() instanceof FluidCanister fluidCanister) {
                        return new FluidHandlerItemStack(ia, JustDireDataComponents.FLUID_CONTAINER.get(), fluidCanister.getMaxMB());
                    }
                    return null;
                },
                JDTRegistration.PortalGunV2.get(),
                JDTRegistration.FluidCanister.get(),
                JDTRegistration.TimeWand.get(),
                JDTRegistration.PolymorphicWand.get(),
                JDTRegistration.PolymorphicWandV2.get()
        );

        // Blocks (exposed to both internal lookups and Fabric Transfer API / Team Reborn Energy)
        Capabilities.registerItemBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof BaseMachineBE)
                        return be.getData(JDTRegistration.MACHINE_HANDLER);
                    return null;
                },
                JDTRegistration.BlockBreakerT1.get(),
                JDTRegistration.BlockBreakerT2.get(),
                JDTRegistration.BlockPlacerT1.get(),
                JDTRegistration.BlockPlacerT2.get(),
                JDTRegistration.ClickerT1.get(),
                JDTRegistration.ClickerT2.get(),
                JDTRegistration.DropperT1.get(),
                JDTRegistration.DropperT2.get(),
                JDTRegistration.EnergyTransmitter.get(),
                JDTRegistration.FluidPlacerT1.get(),
                JDTRegistration.FluidPlacerT2.get(),
                JDTRegistration.FluidCollectorT1.get(),
                JDTRegistration.FluidCollectorT2.get()
        );
        Capabilities.registerItemBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof InventoryHolderBE inventoryHolderBE)
                        return inventoryHolderBE.getInventoryHolderHandler();
                    return null;
                },
                JDTRegistration.InventoryHolder.get()
        );
        Capabilities.registerItemBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof BaseMachineBE)
                        return be.getData(JDTRegistration.GENERATOR_ITEM_HANDLER);
                    return null;
                },
                JDTRegistration.GeneratorT1.get()
        );
        Capabilities.registerItemBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof BaseMachineBE)
                        return be.getData(JDTRegistration.GENERATOR_FLUID_ITEM_HANDLER);
                    return null;
                },
                JDTRegistration.GeneratorFluidT1.get()
        );
        Capabilities.registerItemBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof PlayerAccessorBE playerAccessorBE) {
                        if (be.getLevel().isClientSide()) {
                            return EmptyResourceHandler.<ItemResource>instance();
                        } else {
                            return playerAccessorBE.getPlayerHandler(side);
                        }
                    }
                    return null;
                },
                JDTRegistration.PlayerAccessor.get()
        );
        Capabilities.registerEnergyBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof PoweredMachineBE)
                        return be.getData(JDTRegistration.ENERGYSTORAGE_MACHINES);
                    return null;
                },
                JDTRegistration.BlockBreakerT2.get(),
                JDTRegistration.BlockPlacerT2.get(),
                JDTRegistration.ClickerT2.get(),
                JDTRegistration.SensorT2.get(),
                JDTRegistration.DropperT2.get(),
                JDTRegistration.BlockSwapperT2.get(),
                JDTRegistration.FluidPlacerT2.get(),
                JDTRegistration.FluidCollectorT2.get(),
                JDTRegistration.ParadoxMachine.get()
        );
        Capabilities.registerEnergyBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof PoweredMachineBE)
                        return be.getData(JDTRegistration.ENERGYSTORAGE_GENERATORS);
                    return null;
                },
                JDTRegistration.GeneratorT1.get(),
                JDTRegistration.GeneratorFluidT1.get()
        );
        Capabilities.registerEnergyBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof EnergyTransmitterBE && side != null && side.equals(state.getValue(BlockStateProperties.FACING))) {
                        return be.getData(JDTRegistration.ENERGYSTORAGE_TRANSMITTERS);
                    }
                    return null;
                },
                JDTRegistration.EnergyTransmitter.get()
        );
        Capabilities.registerFluidBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof FluidMachineBE) {
                        return be.getData(JDTRegistration.MACHINE_FLUID_HANDLER);
                    }
                    return null;
                },
                JDTRegistration.FluidPlacerT1.get(),
                JDTRegistration.FluidPlacerT2.get(),
                JDTRegistration.FluidCollectorT1.get(),
                JDTRegistration.FluidCollectorT2.get()
        );
        Capabilities.registerFluidBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof FluidMachineBE) {
                        return be.getData(JDTRegistration.GENERATOR_FLUID_HANDLER);
                    }
                    return null;
                },
                JDTRegistration.GeneratorFluidT1.get()
        );
        Capabilities.registerFluidBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof ParadoxMachineBE) {
                        return be.getData(JDTRegistration.PARADOX_FLUID_HANDLER);
                    }
                    return null;
                },
                JDTRegistration.ParadoxMachine.get()
        );
        Capabilities.registerFluidBlock(
                (level, pos, state, be, side) -> {
                    if (be instanceof ExperienceHolderBE experienceHolderBE) {
                        return experienceHolderBE.getFluidTank();
                    }
                    return null;
                },
                JDTRegistration.ExperienceHolder.get()
        );
    }
}
