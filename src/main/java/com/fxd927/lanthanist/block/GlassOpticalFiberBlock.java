package com.fxd927.lanthanist.block;

import com.fxd927.lanthanist.block.blockentity.GlassOpticalFiberBlockEntity;
import com.fxd927.lanthanist.block.blockentity.SunAbsorberBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class GlassOpticalFiberBlock extends OpticalFiberBlock {
    public GlassOpticalFiberBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new GlassOpticalFiberBlockEntity(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? null : (lvl, pos, st, be) -> ((GlassOpticalFiberBlockEntity) be).tick(lvl, pos, st, (GlassOpticalFiberBlockEntity) be);
    }

    @Override
    public @NotNull MapCodec<? extends DirectionalBlock> codec() {
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof GlassOpticalFiberBlockEntity absorber) {
                // デバッグ用メッセージの表示
                player.sendSystemMessage(Component.literal("光蓄積量: " + absorber.getLightStored() + " / " + absorber.getMaxLightStored() + " Lux"));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
