package com.fxd927.lanthanist.block;

import com.fxd927.lanthanist.block.blockentity.OpticalFiberBlockEntity;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class OpticalFiberBlock extends CableBlock {
    public static final MapCodec<OpticalFiberBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("max_transfer").forGetter(OpticalFiberBlock::getMaxTransfer),
            propertiesCodec()
    ).apply(instance, OpticalFiberBlock::new));

    private final int maxTransfer;

    public OpticalFiberBlock(int maxTransfer, Properties properties) {
        super(properties);
        this.maxTransfer = maxTransfer;
    }

    public int getMaxTransfer() {
        return maxTransfer;
    }

    @Override
    protected @NotNull MapCodec<? extends CableBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new OpticalFiberBlockEntity(pos, state);
    }

    @Override
    public boolean canConnectTo(LevelAccessor levelAccessor, BlockPos pos, Direction direction) {
        return levelAccessor instanceof Level level
                && level.getCapability(LanthanistCapabilities.LightStorage.BLOCK, pos, direction.getOpposite()) != null;
    }
}
