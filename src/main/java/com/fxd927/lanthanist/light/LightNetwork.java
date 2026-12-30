package com.fxd927.lanthanist.light;

import com.fxd927.lanthanist.block.CableBlock;
import com.fxd927.lanthanist.block.LightMeterBlock;
import com.fxd927.lanthanist.block.blockentity.OpticalFiberBlockEntity;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LightNetwork {
    private record Endpoint(BlockPos pos, BlockCapabilityCache<ILightStorage, @Nullable Direction> cache) {
    }

    private final List<Endpoint> endpoints = new ArrayList<>();
    private final LightFlow flow = new LightFlow();
    private int fiberCount;
    private int maxTransfer = Integer.MAX_VALUE;
    private long lastTransferTick = Long.MIN_VALUE;
    private int transferredThisTick;
    private int nextStart;
    private boolean valid = true;
    private boolean distributing;

    private LightNetwork() {
    }

    public static LightNetwork build(ServerLevel level, OpticalFiberBlockEntity start) {
        LightNetwork network = new LightNetwork();
        Set<BlockPos> visited = new HashSet<>();
        Deque<OpticalFiberBlockEntity> queue = new ArrayDeque<>();
        visited.add(start.getBlockPos());
        queue.add(start);

        while (!queue.isEmpty()) {
            OpticalFiberBlockEntity fiber = queue.remove();
            fiber.setNetwork(network);
            network.fiberCount++;
            network.maxTransfer = Math.min(network.maxTransfer, fiber.getMaxTransfer());
            for (Direction direction : Direction.values()) {
                if (!fiber.getBlockState().getValue(CableBlock.getProperty(direction))) continue;
                BlockPos neighborPos = fiber.getBlockPos().relative(direction);
                if (level.isLoaded(neighborPos) && level.getBlockEntity(neighborPos) instanceof OpticalFiberBlockEntity neighbor) {
                    if (visited.add(neighborPos)) queue.add(neighbor);
                } else if (!(level.getBlockState(neighborPos).getBlock() instanceof LightMeterBlock)) {
                    network.endpoints.add(new Endpoint(neighborPos, BlockCapabilityCache.create(
                            LanthanistCapabilities.LightStorage.BLOCK, level, neighborPos, direction.getOpposite())));
                }
            }
        }
        return network;
    }

    public int distribute(Wavelength wavelength, int amount, @Nullable BlockPos source, long gameTime, boolean simulate) {
        int used = gameTime == lastTransferTick ? transferredThisTick : 0;
        int allowed = Math.min(amount, maxTransfer - used);
        if (distributing || allowed <= 0) return 0;
        distributing = true;
        try {
            List<ILightStorage> targets = new ArrayList<>();
            for (Endpoint endpoint : endpoints) {
                if (endpoint.pos().equals(source)) continue;
                ILightStorage storage = endpoint.cache().getCapability();
                if (storage != null && storage.canReceive(wavelength)) targets.add(storage);
            }
            int sent = LightTransfer.distribute(targets, wavelength, allowed, nextStart, simulate);
            if (!simulate) {
                lastTransferTick = gameTime;
                transferredThisTick = used + sent;
                flow.record(wavelength, sent, gameTime);
                if (!targets.isEmpty()) nextStart = (nextStart + 1) % targets.size();
            }
            return sent;
        } finally {
            distributing = false;
        }
    }

    public void invalidate() {
        valid = false;
    }

    public boolean isValid() {
        return valid;
    }

    public LightFlow getFlow() {
        return flow;
    }

    public int getMaxTransfer() {
        return maxTransfer;
    }

    public int getFiberCount() {
        return fiberCount;
    }

    public int getEndpointCount() {
        return endpoints.size();
    }
}
