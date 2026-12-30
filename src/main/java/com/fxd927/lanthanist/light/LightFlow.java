package com.fxd927.lanthanist.light;

import java.util.Map;
import java.util.TreeMap;

public final class LightFlow {
    private static final int WINDOW = 20;

    private Map<Wavelength, Integer> current = new TreeMap<>();
    private Map<Wavelength, Integer> previous = new TreeMap<>();
    private long window = Long.MIN_VALUE;

    public void record(Wavelength wavelength, int amount, long gameTime) {
        advance(gameTime);
        current.merge(wavelength, amount, Integer::sum);
    }

    public Map<Wavelength, Float> perTick(long gameTime) {
        advance(gameTime);
        Map<Wavelength, Float> result = new TreeMap<>();
        previous.forEach((wavelength, amount) -> result.put(wavelength, amount / (float) WINDOW));
        return result;
    }

    private void advance(long gameTime) {
        long now = gameTime / WINDOW;
        if (now == window) return;
        previous = now == window + 1 ? current : new TreeMap<>();
        current = new TreeMap<>();
        window = now;
    }
}
