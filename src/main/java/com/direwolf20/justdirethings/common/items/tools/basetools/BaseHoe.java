package com.direwolf20.justdirethings.common.items.tools.basetools;

import net.minecraft.world.phys.Vec3;
import com.direwolf20.justdirethings.common.items.interfaces.*;
import com.direwolf20.justdirethings.setup.Config;
import com.direwolf20.justdirethings.util.MiningCollect;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import com.direwolf20.justdirethings.compat.capabilities.Capabilities;
import com.direwolf20.justdirethings.compat.transfer.access.ItemAccess;
import com.direwolf20.justdirethings.compat.transfer.energy.EnergyHandler;
import com.direwolf20.justdirethings.compat.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.direwolf20.justdirethings.util.TooltipHelpers.*;

public class BaseHoe extends Item implements ToggleableTool, LeftClickableTool {
    protected final EnumSet<Ability> abilities = EnumSet.noneOf(Ability.class);
    protected final Map<Ability, AbilityParams> abilityParams = new EnumMap<>(Ability.class);

    public BaseHoe(ToolMaterial material, float attackDamageBaseline, float attackSpeedBaseline, Item.Properties pProperties) {
        super(pProperties.hoe(material, attackDamageBaseline, attackSpeedBaseline));
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {
        if (bindDrops(pContext))
            return InteractionResult.SUCCESS;
        ItemStack useStack = pContext.getItemInHand();
        Player player = pContext.getPlayer();
        Level level = pContext.getLevel();
        if (player != null && useStack.getItem() instanceof ToggleableTool toggleableTool && toggleableTool.canUseAbility(useStack, Ability.HAMMER)) {
            List<BlockPos> affectedBlocks = MiningCollect.collect(player, pContext.getClickedPos(), ToggleableTool.getTargetLookDirection(player), player.level(), ToggleableTool.getToolValue(useStack, Ability.HAMMER.getName()), MiningCollect.SizeMode.AUTO, useStack);
            for (BlockPos blockPos : affectedBlocks) {
                BlockState oldState = level.getBlockState(blockPos);
                UseOnContext useOnContext = new UseOnContext(pContext.getLevel(), player, pContext.getHand(), useStack, new BlockHitResult(Vec3.atCenterOf(blockPos), pContext.getClickedFace(), blockPos, pContext.isInside()));
                super.useOn(useOnContext);
                bindSoil(useOnContext);
                if (!level.isClientSide())
                    level.sendBlockUpdated(blockPos, oldState, level.getBlockState(blockPos), 3);
            }
            useOnAbility(pContext);
            return InteractionResult.PASS;
        } else {
            InteractionResult interactionResult = super.useOn(pContext);
            bindSoil(pContext);
            useOnAbility(pContext);
            return interactionResult;
        }
    }

    @Override
    public boolean mineBlock(ItemStack pStack, Level pLevel, BlockState pState, BlockPos pPos, LivingEntity pEntityLiving) {
        return true;  //We handle damage in the BlockEvent.BreakEvent
    }

    @Override
    public void hurtEnemy(ItemStack pStack, LivingEntity pTarget, LivingEntity pAttacker) {
        hurtEnemyAbility(pStack, pTarget, pAttacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        Level level = com.direwolf20.justdirethings.compat.common.TooltipHelper.level(context);
        if (level == null) {
            return;
        }
        List<Component> buffer = new ArrayList<>();
        boolean sneakPressed = Minecraft.getInstance().hasShiftDown();
        appendFEText(stack, buffer);
        if (sneakPressed) {
            appendToolEnabled(stack, buffer);
            appendAbilityList(stack, buffer);
        } else {
            appendToolEnabled(stack, buffer);
            appendShiftForInfo(stack, buffer);
        }
        buffer.forEach(tooltip);
    }

    @Override
    public EnumSet<Ability> getAllAbilities() {
        return abilities;
    }

    @Override
    public EnumSet<Ability> getAbilities() {
        return abilities.stream()
                .filter(ability -> Config.AVAILABLE_ABILITY_MAP.get(ability).get())
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Ability.class)));
    }

    @Override
    public Map<Ability, AbilityParams> getAbilityParamsMap() {
        return abilityParams;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player.isShiftKeyDown())
            openSettings(player);
        useAbility(level, player, hand);
        return super.use(level, player, hand);
    }

        public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        if (stack.getItem() instanceof PoweredTool) {
            EnergyHandler energyStorage = com.direwolf20.justdirethings.compat.capabilities.Capabilities.getItemCapability(Capabilities.Energy.ITEM, stack, ItemAccess.forStack(stack));
            if (energyStorage == null) return amount;
            double reductionFactor = 0;
            if (entity != null && entity.level().getServer() != null) {
                HolderLookup.RegistryLookup<Enchantment> registrylookup = entity.level().getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                int unbreakingLevel = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(registrylookup.getOrThrow(Enchantments.UNBREAKING), stack);
                reductionFactor = Math.min(1.0, unbreakingLevel * 0.1);
            }
            int finalEnergyCost = (int) Math.max(0, amount - (amount * reductionFactor));
            try (Transaction tx = Transaction.openRoot()) {
                energyStorage.extract(finalEnergyCost, tx);
                tx.commit();
            }
            return 0;
        }
        return amount;
    }

        public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        if (stack.getItem() instanceof PoweredTool)
            return enchantment.value().isPrimaryItem(stack) && canAcceptEnchantments(enchantment);
        return enchantment.value().isPrimaryItem(stack);
    }

    private boolean canAcceptEnchantments(Holder<Enchantment> enchantment) {
        return !enchantment.value().effects().has(EnchantmentEffectComponents.REPAIR_WITH_XP);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

        public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return false;
    }

        public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        if (oldStack.is(newStack.getItem())) return false;
        return !ItemStack.isSameItem(oldStack, newStack);
    }
}
