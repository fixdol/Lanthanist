package com.fxd927.lanthanist;

import com.fxd927.lanthanist.registries.LanthanistItems;
import net.minecraft.world.item.Item;

import java.util.stream.Stream;

public final class LanthanistFeatures {
    public static final boolean GRINDING = false;

    public static boolean isVisible(Item item) {
        return GRINDING || Stream.of(LanthanistItems.CRUSHED_RARE_EARTH, LanthanistItems.LIGHT_PRESSURE_ELEMENT, LanthanistItems.ROTATION_PANEL)
                .noneMatch(hidden -> hidden.get() == item);
    }

    private LanthanistFeatures() {
    }
}
