package com.fxd927.lanthanist.light;

import com.fxd927.lanthanist.block.ConvexLensBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public record LensArray(BlockPos center, int radius, int extraLenses) {
    public static final int MAX_RADIUS = 4;
    private static final List<List<BlockPos>> RINGS = IntStream.rangeClosed(0, MAX_RADIUS + 1).mapToObj(LensArray::createRing).toList();

    @Nullable
    public static LensArray find(Level level, BlockPos lens) {
        for (BlockPos center : BlockPos.betweenClosed(lens.offset(-MAX_RADIUS, 0, -MAX_RADIUS), lens.offset(MAX_RADIUS, 0, MAX_RADIUS))) {
            LensArray array = centeredAt(level, center.immutable());
            if (array != null && array.contains(lens)) return array;
        }
        return null;
    }

    public static LensArray findMerged(Level level, BlockPos lens) {
        LensArray array = find(level, lens);
        return array != null && array.isMerged(lens) ? array : new LensArray(lens, 0, 0);
    }

    @Nullable
    public static LensArray centeredAt(Level level, BlockPos center) {
        if (!isLens(level, center)) return null;
        for (int radius = 0; radius <= MAX_RADIUS; radius++) {
            List<BlockPos> ring = ring(center, radius + 1).toList();
            int placed = 0;
            while (placed < ring.size() && isLens(level, ring.get(placed))) placed++;
            if (placed == ring.size() && radius < MAX_RADIUS) continue;

            LensArray array = new LensArray(center, radius, placed);
            boolean isolated = array.getMissing().noneMatch(pos -> isLens(level, pos)) && (placed == 0 || !array.touchesOuterLens(level));
            return isolated ? array : null;
        }
        return null;
    }

    public static boolean isLens(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof ConvexLensBlock;
    }

    public int size() {
        return radius * 2 + 1;
    }

    public boolean isMerged(BlockPos lens) {
        return Math.max(Math.abs(lens.getX() - center.getX()), Math.abs(lens.getZ() - center.getZ())) <= radius;
    }

    public boolean isLargest() {
        return radius == MAX_RADIUS;
    }

    public Stream<BlockPos> getMissing() {
        return ring(center, radius + 1).skip(extraLenses);
    }

    public boolean canGrow(Level level) {
        return !isLargest() && getMissing().allMatch(pos -> level.getBlockState(pos).canBeReplaced()) && !touchesOuterLens(level);
    }

    private boolean contains(BlockPos lens) {
        return isMerged(lens) || ring(center, radius + 1).limit(extraLenses).anyMatch(lens::equals);
    }

    private boolean touchesOuterLens(Level level) {
        return isLargest() || ring(center, radius + 2).anyMatch(pos -> isLens(level, pos));
    }

    private static Stream<BlockPos> ring(BlockPos center, int radius) {
        return RINGS.get(radius).stream().map(center::offset);
    }

    private static List<BlockPos> createRing(int radius) {
        List<BlockPos> ring = new ArrayList<>();
        for (int x = 0; x <= radius; x++) ring.add(new BlockPos(x, 0, -radius));
        for (int z = 1 - radius; z <= radius; z++) ring.add(new BlockPos(radius, 0, z));
        for (int x = radius - 1; x >= -radius; x--) ring.add(new BlockPos(x, 0, radius));
        for (int z = radius - 1; z >= -radius; z--) ring.add(new BlockPos(-radius, 0, z));
        for (int x = 1 - radius; x < 0; x++) ring.add(new BlockPos(x, 0, -radius));
        return ring;
    }
}
