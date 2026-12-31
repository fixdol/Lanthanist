package com.fxd927.lanthanist.light;

import com.fxd927.lanthanist.block.SunAbsorberBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public record SunFocus(int size, int litLenses, int distance) {
    private static final int BASE_GAIN_PER_LENS = 2;
    private static final int GAIN_PER_RADIUS = 5;
    private static final int BASE_FOCAL_LENGTH = 1;
    private static final int FOCAL_LENGTH_PER_RADIUS = 3;
    private static final int MAX_DISTANCE = BASE_FOCAL_LENGTH + FOCAL_LENGTH_PER_RADIUS * LensArray.MAX_RADIUS + 2;

    public static final SunFocus NONE = new SunFocus(0, 0, 0);

    public static SunFocus above(Level level, BlockPos absorber) {
        for (int distance = 1; distance <= MAX_DISTANCE; distance++) {
            BlockPos lens = absorber.above(distance);
            if (!LensArray.isLens(level, lens)) continue;
            LensArray array = LensArray.findMerged(level, lens);
            return array.center().equals(lens) ? of(level, array, distance) : NONE;
        }
        return NONE;
    }

    public static SunFocus below(Level level, BlockPos lens) {
        LensArray array = LensArray.findMerged(level, lens);
        for (int distance = 1; distance <= MAX_DISTANCE; distance++) {
            BlockPos pos = array.center().below(distance);
            if (level.getBlockState(pos).getBlock() instanceof SunAbsorberBlock) return of(level, array, distance);
            if (LensArray.isLens(level, pos)) break;
        }
        return of(level, array, 0);
    }

    private static SunFocus of(Level level, LensArray array, int distance) {
        BlockPos center = array.center();
        int radius = array.radius();
        int lit = (int) BlockPos.betweenClosedStream(center.offset(-radius, 1, -radius), center.offset(radius, 1, radius)).filter(level::canSeeSky).count();
        return new SunFocus(array.size(), lit, distance);
    }

    public int getFocalLength() {
        return BASE_FOCAL_LENGTH + FOCAL_LENGTH_PER_RADIUS * (size / 2);
    }

    public int getMultiplier() {
        if (distance == 0) return 1;
        int gain = litLenses * (BASE_GAIN_PER_LENS + GAIN_PER_RADIUS * (size / 2));
        int focalLength = getFocalLength();
        if (distance <= focalLength) {
            double beamWidth = size - (size - 1.0) * distance / focalLength;
            return 1 + (int) (gain / Math.pow(beamWidth, 3));
        }
        return switch (distance - focalLength) {
            case 1 -> 1 + gain / 2;
            case 2 -> 1 + gain / 4;
            default -> 1;
        };
    }
}
