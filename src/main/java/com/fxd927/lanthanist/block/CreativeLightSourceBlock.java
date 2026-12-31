package com.fxd927.lanthanist.block;

import com.fxd927.lanthanist.block.blockentity.CreativeLightSourceBlockEntity;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class CreativeLightSourceBlock extends BaseEntityBlock {
    public static final MapCodec<CreativeLightSourceBlock> CODEC = simpleCodec(CreativeLightSourceBlock::new);

    public CreativeLightSourceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreativeLightSourceBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, LanthanistBlockEntityTypes.CREATIVE_LIGHT_SOURCE.get(), CreativeLightSourceBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CreativeLightSourceBlockEntity source) {
            player.openMenu(source, buffer -> {
                buffer.writeUtf(source.getWavelength().id());
                buffer.writeVarInt(source.getOutput());
            });
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
