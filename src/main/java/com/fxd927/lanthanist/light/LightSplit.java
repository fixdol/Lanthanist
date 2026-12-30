package com.fxd927.lanthanist.light;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

public record LightSplit(Wavelength input, List<Wavelength> outputs) {
    public static final int PARTS = 3;
    public static final LightSplit WHITE = new LightSplit(Wavelength.WHITE, List.of(Wavelength.RED, Wavelength.GREEN, Wavelength.BLUE));
    public static final List<LightSplit> ALL = List.of(WHITE, monochromatic(Wavelength.RED), monochromatic(Wavelength.GREEN));

    private static LightSplit monochromatic(Wavelength range) {
        double part = (range.max() - range.min()) / (double) PARTS;
        return new LightSplit(range, IntStream.range(0, PARTS)
                .mapToObj(index -> Wavelength.of((int) Math.round(range.max() - part * (index + 0.5))))
                .toList());
    }

    @Nullable
    public static LightSplit of(Wavelength input) {
        for (LightSplit split : ALL) {
            if (split.input.equals(input)) return split;
        }
        return null;
    }

    public LightRequirement requirement() {
        return LightRequirement.exactly(input, PARTS);
    }
}
