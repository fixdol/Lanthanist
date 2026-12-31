package com.fxd927.lanthanist.light;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class LightMessages {
    private LightMessages() {
    }

    public static void sendContents(Player player, ILightStorage storage) {
        player.sendSystemMessage(Component.translatable("message.lanthanist.light.total",
                storage.getLightStored(), storage.getMaxLightStored()));
        for (Wavelength wavelength : storage.getStoredWavelengths()) {
            player.sendSystemMessage(Component.translatable("message.lanthanist.light.entry",
                    coloredName(wavelength), storage.getLightStored(wavelength)));
        }
    }

    private static Component coloredName(Wavelength wavelength) {
        return wavelength.getDisplayName().copy().withColor(wavelength.color());
    }
}
