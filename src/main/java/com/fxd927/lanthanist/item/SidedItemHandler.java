package com.fxd927.lanthanist.item;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public record SidedItemHandler(IItemHandler delegate, boolean allowInsert, boolean allowExtract) implements IItemHandler {
    public static SidedItemHandler input(IItemHandler delegate) {
        return new SidedItemHandler(delegate, true, false);
    }

    public static SidedItemHandler output(IItemHandler delegate) {
        return new SidedItemHandler(delegate, false, true);
    }

    @Override
    public int getSlots() {
        return delegate.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return delegate.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return allowInsert ? delegate.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return allowExtract ? delegate.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return delegate.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return allowInsert && delegate.isItemValid(slot, stack);
    }
}
