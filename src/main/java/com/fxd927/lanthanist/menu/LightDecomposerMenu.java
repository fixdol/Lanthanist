package com.fxd927.lanthanist.menu;

import com.fxd927.lanthanist.block.blockentity.LightDecomposerBlockEntity;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.registries.LanthanistMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.neoforged.neoforge.items.SlotItemHandler;

public class LightDecomposerMenu extends MachineMenu {
    public static final int DATA_PROGRESS = 0;
    public static final int DATA_TIME = 1;
    public static final int DATA_LIGHT = 2;
    public static final int DATA_CAPACITY = 3;
    public static final int DATA_MIN_WAVELENGTH_LOW = 4;
    public static final int DATA_MIN_WAVELENGTH_HIGH = 5;
    public static final int DATA_MAX_WAVELENGTH_LOW = 6;
    public static final int DATA_MAX_WAVELENGTH_HIGH = 7;
    public static final int DATA_COUNT = 8;

    private final ContainerData data;

    public LightDecomposerMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, (LightDecomposerBlockEntity) inventory.player.level().getBlockEntity(buffer.readBlockPos()), new SimpleContainerData(DATA_COUNT));
    }

    public LightDecomposerMenu(int containerId, Inventory inventory, LightDecomposerBlockEntity decomposer, ContainerData data) {
        super(LanthanistMenuTypes.LIGHT_DECOMPOSER.get(), containerId, inventory, decomposer, LightDecomposerBlockEntity.SLOT_COUNT, 1);
        this.data = data;

        addSlot(new SlotItemHandler(decomposer.getItems(), LightDecomposerBlockEntity.INPUT_SLOT, 56, 35));
        addSlot(new SlotItemHandler(decomposer.getItems(), LightDecomposerBlockEntity.OUTPUT_SLOT, 116, 35));
        addSlot(new SlotItemHandler(decomposer.getItems(), LightDecomposerBlockEntity.SECOND_OUTPUT_SLOT, 146, 35));
        addPlayerSlots(inventory);
        addDataSlots(data);
    }

    public int getLight() {
        return data.get(DATA_LIGHT);
    }

    public Wavelength getWavelength() {
        int min = data.get(DATA_MIN_WAVELENGTH_LOW) | data.get(DATA_MIN_WAVELENGTH_HIGH) << 15;
        int max = data.get(DATA_MAX_WAVELENGTH_LOW) | data.get(DATA_MAX_WAVELENGTH_HIGH) << 15;
        return min < Wavelength.MIN_NANOMETERS || max < min || max > Wavelength.MAX_NANOMETERS ? Wavelength.WHITE : Wavelength.range(min, max);
    }

    public int getCapacity() {
        return data.get(DATA_CAPACITY);
    }

    public int getScaledProgress(int size) {
        return scale(data.get(DATA_PROGRESS), data.get(DATA_TIME), size);
    }

    public int getScaledLight(int size) {
        return scale(getLight(), getCapacity(), size);
    }

    private static int scale(int value, int max, int size) {
        return max <= 0 ? 0 : Math.min(size, value * size / max);
    }
}
