package com.fxd927.lanthanist.menu;

import com.fxd927.lanthanist.block.blockentity.CreativeLightSourceBlockEntity;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import com.fxd927.lanthanist.registries.LanthanistMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class CreativeLightSourceMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    @Nullable
    private final CreativeLightSourceBlockEntity source;
    private Wavelength wavelength;
    private int output;

    public CreativeLightSourceMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        super(LanthanistMenuTypes.CREATIVE_LIGHT_SOURCE.get(), containerId);
        this.access = ContainerLevelAccess.NULL;
        this.source = null;
        this.wavelength = Wavelength.byId(buffer.readUtf()).orElse(Wavelength.WHITE);
        this.output = buffer.readVarInt();
    }

    public CreativeLightSourceMenu(int containerId, Inventory inventory, CreativeLightSourceBlockEntity source) {
        super(LanthanistMenuTypes.CREATIVE_LIGHT_SOURCE.get(), containerId);
        this.access = ContainerLevelAccess.create(inventory.player.level(), source.getBlockPos());
        this.source = source;
        this.wavelength = source.getWavelength();
        this.output = source.getOutput();
    }

    public Wavelength getWavelength() {
        return wavelength;
    }

    public int getOutput() {
        return output;
    }

    public void configure(Wavelength wavelength, int output) {
        this.wavelength = wavelength;
        this.output = output;
        if (source != null) source.configure(wavelength, output);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, LanthanistBlocks.CREATIVE_LIGHT_SOURCE.get());
    }
}
