package com.fxd927.lanthanist.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public final class AdjacentCapability<T> {
    private final BlockCapability<T, @Nullable Direction> capability;
    private final Map<Direction, BlockCapabilityCache<T, @Nullable Direction>> caches = new EnumMap<>(Direction.class);

    public AdjacentCapability(BlockCapability<T, @Nullable Direction> capability) {
        this.capability = capability;
    }

    @Nullable
    public T get(ServerLevel level, BlockPos pos, Direction direction) {
        return caches.computeIfAbsent(direction, side ->
                BlockCapabilityCache.create(capability, level, pos.relative(side), side.getOpposite())).getCapability();
    }
}
