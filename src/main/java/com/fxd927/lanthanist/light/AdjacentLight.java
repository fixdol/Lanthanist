package com.fxd927.lanthanist.light;

import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public final class AdjacentLight {
    private final Map<Direction, BlockCapabilityCache<ILightStorage, @Nullable Direction>> caches = new EnumMap<>(Direction.class);

    @Nullable
    public ILightStorage get(ServerLevel level, BlockPos pos, Direction direction) {
        return caches.computeIfAbsent(direction, dir -> BlockCapabilityCache.create(
                LanthanistCapabilities.LightStorage.BLOCK, level, pos.relative(dir), dir.getOpposite()
        )).getCapability();
    }
}
