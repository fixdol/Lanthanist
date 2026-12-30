package com.fxd927.lanthanist.menu;

import com.fxd927.lanthanist.light.LightReading;
import com.fxd927.lanthanist.network.LightMeterPayload;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import com.fxd927.lanthanist.registries.LanthanistMenuTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LightMeterMenu extends AbstractContainerMenu {
    private static final int UPDATE_INTERVAL = 10;

    private final ContainerLevelAccess access;
    private final Player player;
    private int ticks;
    @Nullable
    private List<LightReading> readings;

    public LightMeterMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public LightMeterMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(LanthanistMenuTypes.LIGHT_METER.get(), containerId);
        this.access = access;
        this.player = inventory.player;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (ticks++ % UPDATE_INTERVAL != 0 || !(player instanceof ServerPlayer serverPlayer)) return;
        access.execute((level, pos) -> {
            if (!(level instanceof ServerLevel serverLevel)) return;
            List<LightReading> latest = LightReading.around(serverLevel, pos);
            if (latest.equals(readings)) return;
            readings = latest;
            PacketDistributor.sendToPlayer(serverPlayer, new LightMeterPayload(containerId, latest));
        });
    }

    @Nullable
    public List<LightReading> getReadings() {
        return readings;
    }

    public void setReadings(List<LightReading> readings) {
        this.readings = readings;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, LanthanistBlocks.LIGHT_METER.get());
    }
}
