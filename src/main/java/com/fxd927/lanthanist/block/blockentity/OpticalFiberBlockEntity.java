package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.block.OpticalFiberBlock;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.light.LightNetwork;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public class OpticalFiberBlockEntity extends BlockEntity implements ILightStorageProvider {
    private final Map<Direction, ILightStorage> ports = new EnumMap<>(Direction.class);
    private final ILightStorage unsidedPort = new Port(null);

    @Nullable
    private LightNetwork network;

    public OpticalFiberBlockEntity(BlockPos pos, BlockState blockState) {
        super(LanthanistBlockEntityTypes.OPTICAL_FIBER.get(), pos, blockState);
        for (Direction direction : Direction.values()) {
            ports.put(direction, new Port(pos.relative(direction)));
        }
    }

    @Override
    public ILightStorage getLightStorage(@Nullable Direction side) {
        return side == null ? unsidedPort : ports.get(side);
    }

    public int getMaxTransfer() {
        return getBlockState().getBlock() instanceof OpticalFiberBlock fiber ? fiber.getMaxTransfer() : 0;
    }

    public LightNetwork getOrBuildNetwork(ServerLevel level) {
        if (network == null || !network.isValid()) {
            LightNetwork.build(level, this);
        }
        return network;
    }

    public void setNetwork(@NotNull LightNetwork network) {
        if (this.network != null && this.network != network) this.network.invalidate();
        this.network = network;
    }

    private void invalidateNetwork() {
        if (network != null) {
            network.invalidate();
            network = null;
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(@NotNull BlockState blockState) {
        super.setBlockState(blockState);
        invalidateNetwork();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!(level instanceof ServerLevel)) return;
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = worldPosition.relative(direction);
            if (level.isLoaded(neighborPos) && level.getBlockEntity(neighborPos) instanceof OpticalFiberBlockEntity neighbor) {
                neighbor.invalidateNetwork();
            }
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        invalidateNetwork();
    }

    private int transfer(Wavelength wavelength, int amount, @Nullable BlockPos source, boolean simulate) {
        if (!(level instanceof ServerLevel serverLevel) || isRemoved()) return 0;
        return getOrBuildNetwork(serverLevel).distribute(wavelength, amount, source, serverLevel.getGameTime(), simulate);
    }

    private final class Port implements ILightStorage {
        @Nullable
        private final BlockPos source;

        private Port(@Nullable BlockPos source) {
            this.source = source;
        }

        @Override
        public int receiveLight(Wavelength wavelength, int maxReceive, boolean simulate) {
            return transfer(wavelength, maxReceive, source, simulate);
        }

        @Override
        public int extractLight(Wavelength wavelength, int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getLightStored(Wavelength wavelength) {
            return 0;
        }

        @Override
        public int getLightStored() {
            return 0;
        }

        @Override
        public int getMaxLightStored() {
            return 0;
        }

        @Override
        public Set<Wavelength> getStoredWavelengths() {
            return Set.of();
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive(Wavelength wavelength) {
            return true;
        }
    }
}
