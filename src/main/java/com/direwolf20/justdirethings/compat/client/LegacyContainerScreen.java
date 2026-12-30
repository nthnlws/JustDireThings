package com.direwolf20.justdirethings.compat.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Restores the pre-26.4 container screen hooks (mouse/partial tick parameters, {@code hoveredSlot},
 * {@code extractTooltip} and per-slot rendering) on top of the widget based slot system.
 */
public abstract class LegacyContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected @Nullable Slot hoveredSlot;

    protected LegacyContainerScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    protected LegacyContainerScreen(T menu, Inventory inventory, Component title, int imageWidth, int imageHeight) {
        super(menu, inventory, title, imageWidth, imageHeight);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        SlotWidget hovered = getHoveredSlot();
        hoveredSlot = hovered != null && hovered.slot().isActive() ? hovered.slot() : null;
        extractContents(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
        extractCarriedItem(graphics);
        extractTooltip(graphics, graphics.mouseX(), graphics.mouseY());
    }

    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractContents(graphics);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        extractBackground(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }

    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(graphics);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        extractLabels(graphics, graphics.mouseX(), graphics.mouseY());
    }

    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics);
    }

    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        return getTooltipFromItem(minecraft, stack);
    }

    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (menu.getCarried().isEmpty() && hoveredSlot != null && hoveredSlot.hasItem()) {
            ItemStack stack = hoveredSlot.getItem();
            graphics.setTooltipForNextFrame(font, getTooltipFromContainerItem(stack), stack.getTooltipImage(),
                    mouseX, mouseY, stack.get(DataComponents.TOOLTIP_STYLE));
        }
    }

    /** Draw in place of the normal slot contents, relative to the GUI origin. Return true to skip the default. */
    protected boolean replaceSlot(GuiGraphicsExtractor graphics, Slot slot) {
        return false;
    }

    /** Draw on top of a slot, relative to the GUI origin. */
    protected void decorateSlot(GuiGraphicsExtractor graphics, Slot slot) {
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : menu.slots) {
            widgets.add(new HookedSlotWidget(slot));
        }
        setSlotWidgets(widgets);
    }

    private class HookedSlotWidget extends SlotWidget {
        HookedSlotWidget(Slot slot) {
            super(slot, LegacyContainerScreen.this.minecraft, LegacyContainerScreen.this.imageWidth,
                    LegacyContainerScreen.this.leftPos, LegacyContainerScreen.this.topPos,
                    SlotWidget.defaultTooltip(LegacyContainerScreen.this.minecraft));
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            if (!slot().isActive()) return;
            graphics.pose().pushMatrix();
            graphics.pose().translate(leftPos, topPos);
            boolean replaced = replaceSlot(graphics, slot());
            graphics.pose().popMatrix();
            if (!replaced) {
                super.extractWidgetRenderState(graphics);
            }
            graphics.pose().pushMatrix();
            graphics.pose().translate(leftPos, topPos);
            decorateSlot(graphics, slot());
            graphics.pose().popMatrix();
        }

        @Override
        protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
            // Slot tooltips are drawn by the screen's extractTooltip so subclasses can customise them.
        }
    }
}
