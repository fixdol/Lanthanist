package com.fxd927.lanthanist.block.blockentity;

import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LightAccumulatorBlockEntity extends BlockEntity implements ILightStorage {
    // 蓄電量は大きめに設定
    private static final int MAX_LIGHT = 500000;
    private static final int TRANSFER_RATE = 100; // 1回に送電する速度
    private int lightStored = 0;

    public LightAccumulatorBlockEntity(BlockPos pos, BlockState state) {
        super(LanthanistBlockEntityTypes.LIGHT_ACCUMULATOR.get(), pos, state);
    }

    // Tick処理: もし「出力専用」の面などを作らないなら、自分から隣へ配るロジックが必要です
    public static void tick(Level level, BlockPos pos, BlockState state, LightAccumulatorBlockEntity be) {
        if (level.isClientSide) return;

        // 蓄電器から隣の機械やケーブルへ光を供給する処理
        if (be.lightStored > 0) {
            boolean changed = false;
            for (Direction direction : Direction.values()) {
                ILightStorage target = level.getCapability(LanthanistCapabilities.LightStorage.BLOCK, pos.relative(direction), direction.getOpposite());

                if (target != null && target.canReceive()) {
                    int toSend = Math.min(be.lightStored, TRANSFER_RATE);
                    int accepted = target.receiveLight(toSend, false);
                    if (accepted > 0) {
                        be.lightStored -= accepted;
                        changed = true;
                    }
                }
                if (be.lightStored <= 0) break;
            }
            if (changed) be.setChanged();
        }
    }

    // --- ILightStorage の実装 ---

    @Override
    public int receiveLight(int maxReceive, boolean simulate) {
        if (!canReceive()) return 0;
        int received = Math.min(MAX_LIGHT - lightStored, maxReceive);
        if (!simulate && received > 0) {
            lightStored += received;
            setChanged(); // 値が変わったので保存を要求
        }
        return received;
    }

    @Override
    public int extractLight(int maxExtract, boolean simulate) {
        if (!canExtract()) return 0;
        int extracted = Math.min(lightStored, maxExtract);
        if (!simulate && extracted > 0) {
            lightStored -= extracted;
            setChanged();
        }
        return extracted;
    }

    @Override public int getLightStored() { return lightStored; }
    @Override public int getMaxLightStored() { return MAX_LIGHT; }
    @Override public boolean canExtract() { return true; } // 出力できるように true に変更
    @Override public boolean canReceive() { return true; }

    // --- データの保存と読み込み ---

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("light_stored", this.lightStored);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.lightStored = tag.getInt("light_stored");
    }
}