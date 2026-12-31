package com.fxd927.lanthanist.client;

import com.fxd927.lanthanist.block.blockentity.BasicMachineCasingBlockEntity;
import com.fxd927.lanthanist.client.screen.SpectrumBar;
import com.fxd927.lanthanist.light.LightSplit;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.panel.PanelType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class PanelOverlay {
    private static final int OFFSET_Y = 12;
    private static final int SWATCH = 9;
    private static final int GAP = 4;
    private static final int PADDING = 3;
    private static final int BACKGROUND_COLOR = 0xB0101010;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private PanelOverlay() {
    }

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.level == null) return;
        if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        if (!(minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof BasicMachineCasingBlockEntity casing) || !casing.isSpectroscope()) return;

        Direction side = hit.getDirection();
        if (casing.getPanelType(side) != PanelType.LIGHT_OUTPUT) return;
        int index = casing.getSplitIndex(side);
        if (index >= 0) {
            Wavelength wavelength = casing.getLightSplit().outputs().get(index);
            renderLine(guiGraphics, minecraft, Component.translatable("gui.lanthanist.spectroscope.output", wavelength.getDisplayName(), wavelength.getBandName()), wavelength);
        } else {
            renderLine(guiGraphics, minecraft, Component.translatable("gui.lanthanist.spectroscope.needs_outputs",
                    LightSplit.PARTS, casing.getLightOutputs().size()), Wavelength.WHITE);
        }
    }

    private static void renderLine(GuiGraphics guiGraphics, Minecraft minecraft, Component text, Wavelength wavelength) {
        int width = SWATCH + GAP + minecraft.font.width(text);
        int left = (guiGraphics.guiWidth() - width) / 2;
        int top = guiGraphics.guiHeight() / 2 + OFFSET_Y;
        guiGraphics.fill(left - PADDING, top - PADDING, left + width + PADDING, top + SWATCH + PADDING, BACKGROUND_COLOR);
        SpectrumBar.renderSwatch(guiGraphics, left, top, SWATCH, SWATCH, wavelength);
        guiGraphics.drawString(minecraft.font, text, left + SWATCH + GAP, top + 1, TEXT_COLOR);
    }
}
