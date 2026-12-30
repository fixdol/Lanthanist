package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.block.LightDecomposerBlock;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.light.LightStorage;
import com.fxd927.lanthanist.light.SidedLightStorage;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.menu.LightDecomposerMenu;
import com.fxd927.lanthanist.recipe.LightRecipe;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import com.fxd927.lanthanist.registries.LanthanistRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class LightDecomposerBlockEntity extends BlockEntity implements ILightStorageProvider, MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int SLOT_COUNT = 2;

    private static final int CAPACITY = 10_000;
    private static final int MAX_RECEIVE = 1000;
    private static final int LIT_DURATION = 20;

    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && LanthanistRecipes.LIGHT_DECOMPOSING.find(level, stack) != null;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler automation = new Automation();
    private final LightStorage storage = new LightStorage(CAPACITY, MAX_RECEIVE, 0, this::isUsable) {
        @Override
        protected int getDisposableAmount() {
            return currentRecipe == null ? 0 : getLeftoverOf(currentRecipe.light(), 1);
        }

        @Override
        protected void onChanged() {
            setChanged();
        }
    };
    private final ILightStorage input = SidedLightStorage.input(storage);
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case LightDecomposerMenu.DATA_PROGRESS -> progress;
                case LightDecomposerMenu.DATA_TIME -> time;
                case LightDecomposerMenu.DATA_LIGHT -> storage.getLightStored();
                case LightDecomposerMenu.DATA_CAPACITY -> storage.getMaxLightStored();
                case LightDecomposerMenu.DATA_WAVELENGTH_LOW -> storage.getWavelength().nanometers() & 0x7FFF;
                case LightDecomposerMenu.DATA_WAVELENGTH_HIGH -> storage.getWavelength().nanometers() >> 15;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return LightDecomposerMenu.DATA_COUNT;
        }
    };

    private int progress;
    private int time;
    private int litTicks;
    @Nullable
    private LightRecipe currentRecipe;

    public LightDecomposerBlockEntity(BlockPos pos, BlockState state) {
        super(LanthanistBlockEntityTypes.LIGHT_DECOMPOSER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightDecomposerBlockEntity be) {
        if (be.process()) {
            be.litTicks = LIT_DURATION;
        } else if (be.litTicks > 0) {
            be.litTicks--;
        }

        boolean lit = be.litTicks > 0;
        if (state.getValue(LightDecomposerBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(LightDecomposerBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    private boolean process() {
        LightRecipe recipe = LanthanistRecipes.LIGHT_DECOMPOSING.find(level, items.getStackInSlot(INPUT_SLOT));
        if (recipe == null) {
            currentRecipe = null;
            time = 0;
            resetProgress();
            return false;
        }
        if (currentRecipe != null && !currentRecipe.equals(recipe)) resetProgress();
        currentRecipe = recipe;
        time = recipe.time();

        if (!canOutput(recipe.result())) return false;
        if (!storage.consumeLight(recipe.light(), 1)) return false;

        progress++;
        if (progress >= time) {
            finish(recipe);
            progress = 0;
        }
        setChanged();
        return true;
    }

    private void resetProgress() {
        if (progress == 0) return;
        progress = 0;
        setChanged();
    }

    private boolean canOutput(ItemStack result) {
        ItemStack output = items.getStackInSlot(OUTPUT_SLOT);
        return output.isEmpty() || ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void finish(LightRecipe recipe) {
        ItemStack output = items.getStackInSlot(OUTPUT_SLOT);
        int count = output.getCount() + recipe.result().getCount();
        items.setStackInSlot(OUTPUT_SLOT, recipe.result().copyWithCount(count));
        items.extractItem(INPUT_SLOT, 1, false);
    }

    private boolean isUsable(Wavelength wavelength) {
        if (currentRecipe != null) return currentRecipe.light().accepts(wavelength);
        if (level == null) return false;
        return LanthanistRecipes.LIGHT_DECOMPOSING.all(level).stream()
                .anyMatch(holder -> holder.value().light().accepts(wavelength));
    }

    @Override
    public ILightStorage getLightStorage(@Nullable Direction side) {
        return side == null ? storage : input;
    }

    public ItemStackHandler getItems() {
        return items;
    }

    public IItemHandler getAutomation() {
        return automation;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new LightDecomposerMenu(containerId, playerInventory, this, data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.put("light", storage.serializeNBT(registries));
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
        storage.deserializeNBT(registries, tag.getCompound("light"));
        progress = tag.getInt("progress");
    }

    private final class Automation implements IItemHandler {
        @Override
        public int getSlots() {
            return items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == OUTPUT_SLOT ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return items.isItemValid(slot, stack);
        }
    }
}
