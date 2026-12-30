package com.direwolf20.justdirethings.compat.transfer.item;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.Objects;

public final class ItemResource {
    public static final ItemResource EMPTY = new ItemResource(ItemVariant.blank());

    private final ItemVariant variant;

    private ItemResource(ItemVariant variant) {
        this.variant = variant == null ? ItemVariant.blank() : variant;
    }

    public static ItemResource of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return EMPTY;
        return new ItemResource(ItemVariant.of(stack));
    }

    public static ItemResource of(ItemLike item) {
        if (item == null || item.asItem() == Items.AIR) return EMPTY;
        return new ItemResource(ItemVariant.of(item.asItem()));
    }

    public static ItemResource of(ItemVariant variant) {
        if (variant == null || variant.isBlank()) return EMPTY;
        return new ItemResource(variant);
    }

    public ItemVariant toVariant() {
        return variant;
    }

    public boolean isEmpty() {
        return variant.isBlank();
    }

    public Item getItem() {
        return variant.getItem();
    }

    public Holder<Item> getItemHolder() {
        return variant.getItem().builtInRegistryHolder();
    }

    public boolean is(Item item) {
        return !isEmpty() && variant.isOf(item);
    }

    public boolean is(TagKey<Item> tag) {
        return !isEmpty() && variant.getItem().builtInRegistryHolder().is(tag);
    }

    public boolean is(Holder<Item> holder) {
        return !isEmpty() && variant.getItem().builtInRegistryHolder().equals(holder);
    }

    public ItemStack toStack() {
        return isEmpty() ? ItemStack.EMPTY : variant.toStack(1);
    }

    public ItemStack toStack(int count) {
        if (isEmpty() || count <= 0) return ItemStack.EMPTY;
        return variant.toStack(count);
    }

    public int getMaxStackSize() {
        return isEmpty() ? 0 : toStack(1).getMaxStackSize();
    }

    public <T> T get(DataComponentType<? extends T> type) {
        return isEmpty() ? null : toStack(1).get(type);
    }

    public <T> T getOrDefault(DataComponentType<? extends T> type, T fallback) {
        return isEmpty() ? fallback : toStack(1).getOrDefault(type, fallback);
    }

    public <T> ItemResource with(DataComponentType<T> type, T value) {
        if (isEmpty()) return EMPTY;
        ItemStack stack = toStack(1);
        stack.set(type, value);
        return of(stack);
    }

    public <T> ItemResource without(DataComponentType<T> type) {
        if (isEmpty()) return EMPTY;
        ItemStack stack = toStack(1);
        stack.remove(type);
        return of(stack);
    }

    public DataComponentPatch getComponentsPatch() {
        return variant.getComponentsPatch();
    }

    public DataComponentMap getComponentMap() {
        return getComponents();
    }

    public DataComponentMap getComponents() {
        return variant.getComponents();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemResource that)) return false;
        return Objects.equals(variant, that.variant);
    }

    @Override
    public int hashCode() {
        return variant.hashCode();
    }

    @Override
    public String toString() {
        return isEmpty() ? "ItemResource[EMPTY]" : "ItemResource[" + BuiltInRegistries.ITEM.getKey(getItem()) + "]";
    }
}
