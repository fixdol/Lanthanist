package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.capabilities.AdjacentCapability;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.light.LightTransfer;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.menu.CreativeLightSourceMenu;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class CreativeLightSourceBlockEntity extends BlockEntity implements ILightStorageProvider, MenuProvider {
    public static final int MAX_OUTPUT = 1_000_000;
    private static final int DEFAULT_OUTPUT = 100;

    private final ILightStorage source = new Source();
    private final AdjacentCapability<ILightStorage> adjacent = new AdjacentCapability<>(LanthanistCapabilities.LightStorage.BLOCK);
    private Wavelength wavelength = Wavelength.WHITE;
    private int output = DEFAULT_OUTPUT;

    public CreativeLightSourceBlockEntity(BlockPos pos, BlockState state) {
        super(LanthanistBlockEntityTypes.CREATIVE_LIGHT_SOURCE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CreativeLightSourceBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        int budget = be.output;
        for (Direction direction : Direction.values()) {
            if (budget <= 0) break;
            ILightStorage target = be.adjacent.get(serverLevel, pos, direction);
            if (target != null) budget -= LightTransfer.move(be.source, target, budget);
        }
    }

    public Wavelength getWavelength() {
        return wavelength;
    }

    public int getOutput() {
        return output;
    }

    public void configure(Wavelength wavelength, int output) {
        this.wavelength = wavelength;
        this.output = Mth.clamp(output, 0, MAX_OUTPUT);
        setChanged();
    }

    @Override
    public ILightStorage getLightStorage(@Nullable Direction side) {
        return source;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CreativeLightSourceMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("wavelength", wavelength.id());
        tag.putInt("output", output);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        wavelength = Wavelength.byId(tag.getString("wavelength")).orElse(Wavelength.WHITE);
        output = Mth.clamp(tag.getInt("output"), 0, MAX_OUTPUT);
    }

    private final class Source implements ILightStorage {
        @Override
        public int receiveLight(Wavelength wavelength, int maxReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractLight(Wavelength requested, int maxExtract, boolean simulate) {
            return Math.max(0, Math.min(maxExtract, getLightStored(requested)));
        }

        @Override
        public int getLightStored(Wavelength requested) {
            return requested.equals(wavelength) ? output : 0;
        }

        @Override
        public int getLightStored() {
            return output;
        }

        @Override
        public int getMaxLightStored() {
            return output;
        }

        @Override
        public Set<Wavelength> getStoredWavelengths() {
            return output > 0 ? Set.of(wavelength) : Set.of();
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive(Wavelength wavelength) {
            return false;
        }
    }
}
