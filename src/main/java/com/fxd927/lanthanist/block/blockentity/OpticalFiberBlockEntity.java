package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.block.OpticalFiberBlock;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.light.LightStorage;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;

public abstract class OpticalFiberBlockEntity extends CableBlockEntity<OpticalFiberBlockEntity> implements ILightStorageProvider {
    protected final int maxEnergyTransfer;
    protected final LightStorage lightStorage;

    public OpticalFiberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int maxEnergyTransfer) {
        super(type, pos, blockState);

        this.maxEnergyTransfer = maxEnergyTransfer;
        this.lightStorage = new LightStorage(4000, 4000, maxEnergyTransfer);
    }

    @Override
    public ILightStorage getLightStorage() {
        return lightStorage;
    }

    public void tick(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull OpticalFiberBlockEntity blockEntity) {
        if (level.isClientSide) return;
        int currentEnergy = lightStorage.getLightStored();

        if (currentEnergy <= 0) return;


    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);

        lightStorage.receiveLight(tag.getInt("energy"), false);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);

        tag.putInt("light", lightStorage.getLightStored());
    }
}