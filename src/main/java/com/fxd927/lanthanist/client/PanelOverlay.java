package com.fxd927.lanthanist.client;

import com.fxd927.lanthanist.block.ConvexLensBlock;
import com.fxd927.lanthanist.block.SunAbsorberBlock;
import com.fxd927.lanthanist.block.blockentity.BasicMachineCasingBlockEntity;
import com.fxd927.lanthanist.client.screen.SpectrumBar;
import com.fxd927.lanthanist.light.LightSplit;
import com.fxd927.lanthanist.light.LensArray;
import com.fxd927.lanthanist.light.SunFocus;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.panel.PanelType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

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

        Block block = minecraft.level.getBlockState(hit.getBlockPos()).getBlock();
        if (block instanceof ConvexLensBlock) {
            renderFocus(guiGraphics, minecraft, SunFocus.below(minecraft.level, hit.getBlockPos()), LensArray.find(minecraft.level, hit.getBlockPos()));
        } else if (block instanceof SunAbsorberBlock) {
            SunFocus focus = SunFocus.above(minecraft.level, hit.getBlockPos());
            if (focus.distance() > 0) renderFocus(guiGraphics, minecraft, focus, LensArray.find(minecraft.level, hit.getBlockPos().above(focus.distance())));
        } else if (minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof BasicMachineCasingBlockEntity casing && casing.isSpectroscope()) {
            renderSplitOutput(guiGraphics, minecraft, casing, hit.getDirection());
        }
    }

    private static void renderFocus(GuiGraphics guiGraphics, Minecraft minecraft, SunFocus focus, @Nullable LensArray array) {
        Component text = focus.distance() == 0
                ? Component.translatable("gui.lanthanist.lens.no_absorber", focus.size(), focus.getFocalLength())
                : Component.translatable("gui.lanthanist.lens.focus", focus.getMultiplier(), focus.size(), focus.distance(), focus.getFocalLength());
        renderLine(guiGraphics, minecraft, text, Wavelength.WHITE, 0);
        if (array == null) {
            renderLine(guiGraphics, minecraft, Component.translatable("gui.lanthanist.lens.irregular"), Wavelength.WHITE, 1);
        } else if (array.extraLenses() > 0) {
            renderLine(guiGraphics, minecraft, Component.translatable("gui.lanthanist.lens.growing", array.getMissing().count(), array.size() + 2), Wavelength.WHITE, 1);
        }
    }

    private static void renderSplitOutput(GuiGraphics guiGraphics, Minecraft minecraft, BasicMachineCasingBlockEntity casing, Direction side) {
        if (casing.getPanelType(side) != PanelType.LIGHT_OUTPUT) return;
        int index = casing.getSplitIndex(side);
        if (index >= 0) {
            Wavelength wavelength = casing.getLightSplit().outputs().get(index);
            renderLine(guiGraphics, minecraft, Component.translatable("gui.lanthanist.spectroscope.output", wavelength.getDisplayName(), wavelength.getBandName()), wavelength, 0);
        } else {
            renderLine(guiGraphics, minecraft, Component.translatable("gui.lanthanist.spectroscope.needs_outputs",
                    LightSplit.PARTS, casing.getLightOutputs().size()), Wavelength.WHITE, 0);
        }
    }

    private static void renderLine(GuiGraphics guiGraphics, Minecraft minecraft, Component text, Wavelength wavelength, int line) {
        int width = SWATCH + GAP + minecraft.font.width(text);
        int left = (guiGraphics.guiWidth() - width) / 2;
        int top = guiGraphics.guiHeight() / 2 + OFFSET_Y + line * (SWATCH + PADDING * 2 + 1);
        guiGraphics.fill(left - PADDING, top - PADDING, left + width + PADDING, top + SWATCH + PADDING, BACKGROUND_COLOR);
        SpectrumBar.renderSwatch(guiGraphics, left, top, SWATCH, SWATCH, wavelength);
        guiGraphics.drawString(minecraft.font, text, left + SWATCH + GAP, top + 1, TEXT_COLOR);
    }
}
