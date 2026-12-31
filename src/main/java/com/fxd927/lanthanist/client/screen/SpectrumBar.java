package com.fxd927.lanthanist.client.screen;

import com.fxd927.lanthanist.light.Wavelength;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Collection;

public final class SpectrumBar {
    public static final int WIDTH = 180;
    public static final int HEIGHT = 10;

    private static final int OPAQUE = 0xFF000000;
    private static final int LABEL_COLOR = 0x404040;
    private static final int MIN = 300;
    private static final int MAX = 900;

    private SpectrumBar() {
    }

    public static void render(GuiGraphics guiGraphics, Font font, int left, int top, Collection<Wavelength> wavelengths) {
        boolean bright = wavelengths.contains(Wavelength.WHITE);
        int bottom = top + HEIGHT;
        for (int x = 0; x < WIDTH; x++) {
            int color = Wavelength.of(nanometersAt(x)).color();
            guiGraphics.fill(left + x, top, left + x + 1, bottom, OPAQUE | (bright ? color : (color & 0xFCFCFC) >> 2));
        }
        for (Wavelength wavelength : wavelengths) {
            if (wavelength.isWhite()) continue;
            if (wavelength.isRange()) {
                int start = left + positionOf(wavelength.min());
                int width = Math.max(1, positionOf(wavelength.max()) - positionOf(wavelength.min()));
                guiGraphics.fill(start - 1, top - 2, start + width + 1, bottom + 2, 0xFFFFFFFF);
                renderSwatch(guiGraphics, start, top - 1, width, HEIGHT + 2, wavelength);
                continue;
            }
            int x = left + positionOf(wavelength.nanometers());
            guiGraphics.fill(x - 2, top - 2, x + 3, bottom + 2, 0xFFFFFFFF);
            guiGraphics.fill(x - 1, top - 1, x + 2, bottom + 1, OPAQUE | wavelength.color());
        }
        renderLabel(guiGraphics, font, left, bottom, 340, "ultraviolet");
        renderLabel(guiGraphics, font, left, bottom, 580, "visible");
        renderLabel(guiGraphics, font, left, bottom, 840, "infrared");
    }

    public static void renderSwatch(GuiGraphics guiGraphics, int left, int top, int width, int height, Wavelength wavelength) {
        for (int x = 0; x < width; x++) {
            int color = wavelength.isRange()
                    ? Wavelength.of(wavelength.min() + (wavelength.max() - wavelength.min()) * x / Math.max(1, width - 1)).color()
                    : wavelength.color();
            guiGraphics.fill(left + x, top, left + x + 1, top + height, OPAQUE | color);
        }
    }

    public static int nanometersAt(double x) {
        return Mth.clamp((int) (MIN + x * (MAX - MIN) / WIDTH), MIN, MAX);
    }

    private static int positionOf(int nanometers) {
        return Mth.clamp((nanometers - MIN) * WIDTH / (MAX - MIN), 0, WIDTH - 1);
    }

    private static void renderLabel(GuiGraphics guiGraphics, Font font, int left, int bottom, int nanometers, String band) {
        Component text = Component.translatable("light.lanthanist.band." + band);
        guiGraphics.drawString(font, text, left + positionOf(nanometers) - font.width(text) / 2, bottom + 5, LABEL_COLOR, false);
    }
}
