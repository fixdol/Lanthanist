package com.fxd927.lanthanist.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class MachineMenu extends AbstractContainerMenu {
    private static final int PLAYER_SLOT_COUNT = 36;
    private static final int HOTBAR_SLOT_COUNT = 9;

    private final ContainerLevelAccess access;
    private final Block block;
    private final int machineSlots;
    private final int insertSlots;

    protected MachineMenu(MenuType<?> type, int containerId, Inventory inventory, BlockEntity machine, int machineSlots, int insertSlots) {
        super(type, containerId);
        this.access = ContainerLevelAccess.create(inventory.player.level(), machine.getBlockPos());
        this.block = machine.getBlockState().getBlock();
        this.machineSlots = machineSlots;
        this.insertSlots = insertSlots;
    }

    protected void addPlayerSlots(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        int playerEnd = machineSlots + PLAYER_SLOT_COUNT;
        int hotbarStart = playerEnd - HOTBAR_SLOT_COUNT;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, playerEnd, true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, insertSlots, false)) {
            boolean moved = index < hotbarStart
                    ? moveItemStackTo(stack, hotbarStart, playerEnd, false)
                    : moveItemStackTo(stack, machineSlots, hotbarStart, false);
            if (!moved) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, block);
    }
}
