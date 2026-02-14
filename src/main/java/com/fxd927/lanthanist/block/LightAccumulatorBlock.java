package com.fxd927.lanthanist.block;

import com.fxd927.lanthanist.block.blockentity.LightAccumulatorBlockEntity;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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

public class LightAccumulatorBlock extends BaseEntityBlock {
    // 1.21.1 で推奨されるシンプルな Codec 実装
    public static final MapCodec<LightAccumulatorBlock> CODEC = simpleCodec(LightAccumulatorBlock::new);

    public LightAccumulatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    // ブロックのモデルを正常に表示するために必要
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LightAccumulatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // 蓄電器が自分から光を隣に送る（プッシュする）ために Ticker が必要です
        if (level.isClientSide) return null;

        return createTickerHelper(type, LanthanistBlockEntityTypes.LIGHT_ACCUMULATOR.get(), LightAccumulatorBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof LightAccumulatorBlockEntity tank) {
                // チャット欄に現在の蓄電量を表示
                player.sendSystemMessage(Component.literal("光蓄積量: " + tank.getLightStored() + " / " + tank.getMaxLightStored() + " Lux"));
            }
        }
        return InteractionResult.SUCCESS;
    }
}