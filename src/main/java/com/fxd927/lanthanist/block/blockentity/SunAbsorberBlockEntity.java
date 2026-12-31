package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.capabilities.AdjacentCapability;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.light.LightStorage;
import com.fxd927.lanthanist.light.LightTransfer;
import com.fxd927.lanthanist.light.SunFocus;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SunAbsorberBlockEntity extends BlockEntity implements ILightStorageProvider {
    private static final int CAPACITY = 2000;
    private static final int GENERATION_RATE = 1;
    private static final int MAX_EXTRACT = 2000;
    private static final int FOCUS_UPDATE_INTERVAL = 20;

    private final LightStorage storage = new LightStorage(CAPACITY, 0, MAX_EXTRACT) {
        @Override
        protected void onChanged() {
            setChanged();
        }
    };
    private final AdjacentCapability<ILightStorage> adjacent = new AdjacentCapability<>(LanthanistCapabilities.LightStorage.BLOCK);

    private int focusCooldown;
    private int focusMultiplier = 1;

    public SunAbsorberBlockEntity(BlockPos pos, BlockState state) {
        super(LanthanistBlockEntityTypes.SUN_ABSORBER.get(), pos, state);
    }

    @Override
    @Nullable
    public ILightStorage getLightStorage(@Nullable Direction side) {
        return side == Direction.UP ? null : storage;
    }

    private int getFocusMultiplier(Level level) {
        if (--focusCooldown <= 0) {
            focusCooldown = FOCUS_UPDATE_INTERVAL;
            focusMultiplier = SunFocus.above(level, worldPosition).getMultiplier();
        }
        return focusMultiplier;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SunAbsorberBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        if (level.isDay() && !level.isRaining() && level.canSeeSky(pos.above())) {
            be.storage.generateLight(Wavelength.WHITE, GENERATION_RATE * be.getFocusMultiplier(level));
        }

        int budget = MAX_EXTRACT;
        for (Direction direction : Direction.values()) {
            if (budget <= 0 || be.storage.getLightStored() <= 0) break;
            if (direction == Direction.UP) continue;
            ILightStorage target = be.adjacent.get(serverLevel, pos, direction);
            if (target != null) budget -= LightTransfer.move(be.storage, target, budget);
        }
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
