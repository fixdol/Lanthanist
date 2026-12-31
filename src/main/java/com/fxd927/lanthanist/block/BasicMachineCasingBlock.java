package com.fxd927.lanthanist.block;

import com.fxd927.lanthanist.block.blockentity.BasicMachineCasingBlockEntity;
import com.fxd927.lanthanist.panel.PanelType;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BasicMachineCasingBlock extends BaseEntityBlock {
    public static final MapCodec<BasicMachineCasingBlock> CODEC = simpleCodec(BasicMachineCasingBlock::new);

    public BasicMachineCasingBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (PanelType.of(stack) == null
                || !(level.getBlockEntity(pos) instanceof BasicMachineCasingBlockEntity casing)
                || !casing.getPanel(hitResult.getDirection()).isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && casing.insertPanel(hitResult.getDirection(), stack)) {
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BasicMachineCasingBlockEntity casing) {
            ItemStack removed = casing.removePanel(hitResult.getDirection());
            if (!removed.isEmpty()) {
                if (!player.getInventory().add(removed)) player.drop(removed, false);
                level.playSound(null, pos, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof BasicMachineCasingBlockEntity casing) {
            for (Direction direction : Direction.values()) {
                popResource(level, pos, casing.getPanel(direction));
            }
            for (int slot = 0; slot < casing.getInventory().getSlots(); slot++) {
                popResource(level, pos, casing.getInventory().getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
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
        return new BasicMachineCasingBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, LanthanistBlockEntityTypes.BASIC_MACHINE_CASING.get(), BasicMachineCasingBlockEntity::serverTick);
    }
}
