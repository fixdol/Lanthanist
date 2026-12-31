package com.fxd927.lanthanist.light;

import java.util.List;

public final class LightTransfer {
    private LightTransfer() {
    }

    public static int move(ILightStorage from, ILightStorage to, int max) {
        int moved = 0;
        for (Wavelength wavelength : from.getStoredWavelengths()) {
            if (moved >= max) break;
            if (!to.canReceive(wavelength)) continue;
            int available = from.extractLight(wavelength, max - moved, true);
            if (available <= 0) continue;
            int accepted = to.receiveLight(wavelength, available, false);
            if (accepted > 0) {
                moved += from.extractLight(wavelength, accepted, false);
            }
        }
        return moved;
    }

    public static int distribute(List<ILightStorage> targets, Wavelength wavelength, int amount, int start, boolean simulate) {
        int count = targets.size();
        if (count == 0 || amount <= 0) return 0;

        int[] demand = new int[count];
        int[] share = new int[count];
        for (int i = 0; i < count; i++) {
            demand[i] = targets.get(i).receiveLight(wavelength, amount, true);
        }

        int remaining = amount;
        boolean progressed = true;
        while (remaining > 0 && progressed) {
            progressed = false;
            int open = 0;
            for (int i = 0; i < count; i++) {
                if (share[i] < demand[i]) open++;
            }
            if (open == 0) break;
            int each = Math.max(1, remaining / open);
            for (int n = 0; n < count && remaining > 0; n++) {
                int i = Math.floorMod(start + n, count);
                int give = Math.min(remaining, Math.min(each, demand[i] - share[i]));
                if (give > 0) {
                    share[i] += give;
                    remaining -= give;
                    progressed = true;
                }
            }
        }
        if (simulate) return amount - remaining;

        int sent = 0;
        for (int i = 0; i < count; i++) {
            if (share[i] > 0) sent += targets.get(i).receiveLight(wavelength, share[i], false);
        }
        return sent;
    }
}
