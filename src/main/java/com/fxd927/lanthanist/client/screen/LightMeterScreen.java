package com.fxd927.lanthanist.client.screen;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.light.LightReading;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.menu.LightMeterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class LightMeterScreen extends AbstractContainerScreen<LightMeterMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "textures/gui/container/light_meter.png");
    private static final int OPAQUE = 0xFF000000;
    private static final int SPECTRUM_X = 10;
    private static final int SPECTRUM_Y = 20;
    private static final int LIST_X = 10;
    private static final int LIST_Y = 50;
    private static final int LIST_WIDTH = 180;
    private static final int LIST_HEIGHT = 120;
    private static final int LINE_HEIGHT = 11;
    private static final int GAP = 6;
    private static final int NAME_COLOR = 0xFFFFFF;
    private static final int DETAIL_COLOR = 0xA8B4C0;
    private static final int AMOUNT_COLOR = 0xFFE9A0;

    private int scroll;

    public LightMeterScreen(LightMeterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 200;
        imageHeight = 180;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        renderSpectrum(guiGraphics);
        renderReadings(guiGraphics);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (int) Math.round(scrollY * LINE_HEIGHT), 0, maxScroll());
        return true;
    }

    private void renderSpectrum(GuiGraphics guiGraphics) {
        List<Wavelength> wavelengths = readings().stream()
                .flatMap(reading -> reading.entries().stream())
                .map(LightReading.Entry::wavelength)
                .distinct()
                .toList();
        SpectrumBar.render(guiGraphics, font, leftPos + SPECTRUM_X, topPos + SPECTRUM_Y, wavelengths);
    }

    private void renderReadings(GuiGraphics guiGraphics) {
        int left = leftPos + LIST_X;
        int right = left + LIST_WIDTH;
        int top = topPos + LIST_Y;
        if (menu.getReadings() == null) return;
        if (readings().isEmpty()) {
            guiGraphics.drawWordWrap(font, Component.translatable("gui.lanthanist.light_meter.nothing"), left + 5, top + 5, LIST_WIDTH - 10, DETAIL_COLOR);
            return;
        }

        scroll = Math.min(scroll, maxScroll());
        guiGraphics.enableScissor(left, top, right, top + LIST_HEIGHT);
        int y = top + 4 - scroll;
        for (LightReading reading : readings()) {
            guiGraphics.drawString(font, reading.name(), left + 5, y, NAME_COLOR, false);
            y += LINE_HEIGHT;
            for (Component detail : reading.details()) {
                guiGraphics.drawString(font, detail, left + 5, y, DETAIL_COLOR, false);
                y += LINE_HEIGHT;
            }
            if (reading.entries().isEmpty()) {
                guiGraphics.drawString(font, Component.translatable("gui.lanthanist.light_meter.no_light"), left + 5, y, DETAIL_COLOR, false);
                y += LINE_HEIGHT;
            }
            for (LightReading.Entry entry : reading.entries()) {
                Wavelength wavelength = entry.wavelength();
                guiGraphics.fill(left + 5, y, left + 15, y + 18, 0xFFFFFFFF);
                guiGraphics.fill(left + 6, y + 1, left + 14, y + 17, OPAQUE | wavelength.color());
                guiGraphics.drawString(font, wavelength.getDisplayName(), left + 20, y, NAME_COLOR, false);
                guiGraphics.drawString(font, entry.amount(), right - 6 - font.width(entry.amount()), y, AMOUNT_COLOR, false);
                guiGraphics.drawString(font, wavelength.getBandName(), left + 20, y + LINE_HEIGHT - 1, DETAIL_COLOR, false);
                y += LINE_HEIGHT * 2;
            }
            y += GAP;
        }
        guiGraphics.disableScissor();

        int maxScroll = maxScroll();
        if (maxScroll > 0) {
            int barHeight = Math.max(8, LIST_HEIGHT * LIST_HEIGHT / (LIST_HEIGHT + maxScroll));
            int barY = top + (LIST_HEIGHT - barHeight) * scroll / maxScroll;
            guiGraphics.fill(right - 3, barY, right - 1, barY + barHeight, OPAQUE | DETAIL_COLOR);
        }
    }

    private int maxScroll() {
        int height = 4;
        for (LightReading reading : readings()) {
            int lines = 1 + reading.details().size() + Math.max(1, reading.entries().size() * 2);
            height += lines * LINE_HEIGHT + GAP;
        }
        return Math.max(0, height - LIST_HEIGHT);
    }

    private List<LightReading> readings() {
        List<LightReading> readings = menu.getReadings();
        return readings == null ? List.of() : readings;
    }
}
