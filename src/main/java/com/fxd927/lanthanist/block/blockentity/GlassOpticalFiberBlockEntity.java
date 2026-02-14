package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class GlassOpticalFiberBlockEntity extends OpticalFiberBlockEntity {
    public GlassOpticalFiberBlockEntity(BlockPos pos, BlockState blockState) {
        super(LanthanistBlockEntityTypes.GLASS_OPTICAL_FIBER_BLOCK.get(), pos, blockState, 1000);
    }

    public int getLightStored() { return lightStorage.getLightStored(); }
    public int getMaxLightStored() { return lightStorage.getMaxLightStored(); }
}
