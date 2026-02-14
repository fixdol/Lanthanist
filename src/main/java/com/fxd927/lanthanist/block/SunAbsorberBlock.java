package com.fxd927.lanthanist.block;

import com.fxd927.lanthanist.block.blockentity.SunAbsorberBlockEntity;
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

public class SunAbsorberBlock extends BaseEntityBlock {
    // 1.21.1で推奨されるシンプルなCodecの定義
    public static final MapCodec<SunAbsorberBlock> CODEC = simpleCodec(SunAbsorberBlock::new);

    public SunAbsorberBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    // これがないとブロックが透明（不可視）になってしまうことがあります
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SunAbsorberBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // クライアント側では計算を行わない（サーバー側のみ）
        if (level.isClientSide) return null;

        // BlockEntityTypeが一致するか確認し、SunAbsorberBlockEntityのtickメソッドを呼び出す
        return createTickerHelper(type, LanthanistBlockEntityTypes.SUN_ABSORBER.get(), SunAbsorberBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof SunAbsorberBlockEntity absorber) {
                // デバッグ用メッセージの表示
                player.sendSystemMessage(Component.literal("光蓄積量: " + absorber.getLightStored() + " / " + absorber.getMaxLightStored() + " Lux"));
            }
        }
        return InteractionResult.SUCCESS;
    }
}