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

public class SunAbsorberBlockEntity extends BlockEntity implements ILightStorage {
    private static final int MAX_LIGHT = 1000;
    private static final int GENERATION_RATE = 5; // 動作確認しやすいよう少し上げました
    private static final int TRANSFER_RATE = 20; // 1回に送電する量
    private int lightStored = 0;

    public SunAbsorberBlockEntity(BlockPos pos, BlockState state) {
        super(LanthanistBlockEntityTypes.SUN_ABSORBER.get(), pos, state);
    }

    // Tick処理: 発電と送電の両方を行います
    public static void tick(Level level, BlockPos pos, BlockState state, SunAbsorberBlockEntity be) {
        if (level.isClientSide) return;

        boolean changed = false;

        // 1. 発電ロジック
        // 直上が空が見える状態で、かつ昼間であれば発電
        if (level.isDay() && !level.isRaining() && level.canSeeSky(pos.above())) {
            if (be.lightStored < MAX_LIGHT) {
                be.lightStored = Math.min(be.lightStored + GENERATION_RATE, MAX_LIGHT);
                changed = true;
            }
        }

        // 2. 送電（プッシュ）ロジック
        if (be.lightStored > 0) {
            for (Direction direction : Direction.values()) {
                // 隣接ブロックの ILightStorage Capability を取得
                ILightStorage targetStorage = level.getCapability(LanthanistCapabilities.LightStorage.BLOCK, pos.relative(direction), direction.getOpposite());

                if (targetStorage != null && targetStorage.canReceive()) {
                    int toSend = Math.min(be.lightStored, TRANSFER_RATE);
                    int accepted = targetStorage.receiveLight(toSend, false);

                    if (accepted > 0) {
                        be.lightStored -= accepted;
                        changed = true;
                    }
                }
                if (be.lightStored <= 0) break;
            }
        }

        // データに変更があった場合は保存を要求
        if (changed) {
            be.setChanged();
        }
    }

    // --- ILightStorage の実装 ---

    @Override
    public int receiveLight(int maxReceive, boolean simulate) {
        // このブロックは発電機なので外部からは受け入れない設定
        return 0;
    }

    @Override
    public int extractLight(int maxExtract, boolean simulate) {
        int energyExtracted = Math.min(lightStored, maxExtract);
        if (!simulate) {
            lightStored -= energyExtracted;
        }
        return energyExtracted;
    }

    @Override public int getLightStored() { return lightStored; }
    @Override public int getMaxLightStored() { return MAX_LIGHT; }
    @Override public boolean canExtract() { return true; }
    @Override public boolean canReceive() { return false; }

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