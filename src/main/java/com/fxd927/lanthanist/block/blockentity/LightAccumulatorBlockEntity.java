package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.block.LightAccumulatorBlock;
import com.fxd927.lanthanist.capabilities.AdjacentCapability;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.light.LightStorage;
import com.fxd927.lanthanist.light.LightTransfer;
import com.fxd927.lanthanist.light.SidedLightStorage;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LightAccumulatorBlockEntity extends BlockEntity implements ILightStorageProvider {
    private static final int CAPACITY = 500_000;
    private static final int MAX_RECEIVE = 1000;
    private static final int MAX_EXTRACT = 100;
    private static final int LIT_DURATION = 20;

    private final LightStorage storage = new LightStorage(CAPACITY, MAX_RECEIVE, MAX_EXTRACT) {
        @Override
        protected void onChanged() {
            setChanged();
        }
    };
    private final ILightStorage input = SidedLightStorage.input(storage);
    private final ILightStorage output = SidedLightStorage.output(storage);
    private final AdjacentCapability<ILightStorage> adjacent = new AdjacentCapability<>(LanthanistCapabilities.LightStorage.BLOCK);

    private int litTicks;

    public LightAccumulatorBlockEntity(BlockPos pos, BlockState state) {
        super(LanthanistBlockEntityTypes.LIGHT_ACCUMULATOR.get(), pos, state);
    }

    @Override
    public ILightStorage getLightStorage(@Nullable Direction side) {
        if (side == null) return storage;
        return side == getBlockState().getValue(LightAccumulatorBlock.FACING) ? output : input;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightAccumulatorBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        be.updateLit(state);
        if (be.storage.getLightStored() <= 0) return;

        ILightStorage target = be.adjacent.get(serverLevel, pos, state.getValue(LightAccumulatorBlock.FACING));
        if (target != null) LightTransfer.move(be.storage, target, MAX_EXTRACT);
    }

    private void updateLit(BlockState state) {
        litTicks = storage.getLightStored() > 0 ? LIT_DURATION : Math.max(0, litTicks - 1);
        boolean lit = litTicks > 0;
        if (state.getValue(LightAccumulatorBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(LightAccumulatorBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        boolean turned = getBlockState().getValue(LightAccumulatorBlock.FACING) != state.getValue(LightAccumulatorBlock.FACING);
        super.setBlockState(state);
        if (turned) invalidateCapabilities();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("light", storage.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storage.deserializeNBT(registries, tag.getCompound("light"));
    }
}
