package com.fxd927.lanthanist.client.screen;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.block.blockentity.CreativeLightSourceBlockEntity;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.menu.CreativeLightSourceMenu;
import com.fxd927.lanthanist.network.CreativeLightSourcePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.function.IntConsumer;

public class CreativeLightSourceScreen extends AbstractContainerScreen<CreativeLightSourceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "textures/gui/container/creative_light_source.png");
    private static final int SPECTRUM_X = 10;
    private static final int SPECTRUM_Y = 20;
    private static final int WAVELENGTH_Y = 50;
    private static final int OUTPUT_Y = 72;
    private static final int STATUS_Y = 95;
    private static final int LABEL_COLOR = 0x404040;
    private static final int VALID_COLOR = 0xE0E0E0;
    private static final int INVALID_COLOR = 0xFF5555;

    private EditBox wavelengthBox;
    private EditBox outputBox;
    private boolean picking;
    private boolean updating;

    public CreativeLightSourceScreen(CreativeLightSourceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 200;
        imageHeight = 120;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
        wavelengthBox = addNumberBox(76, WAVELENGTH_Y, 52, Wavelength.MIN_NANOMETERS, Wavelength.MAX_NANOMETERS,
                nanometers -> configure(Wavelength.of(nanometers), menu.getOutput()));
        outputBox = addNumberBox(112, OUTPUT_Y, 78, 0, CreativeLightSourceBlockEntity.MAX_OUTPUT,
                output -> configure(menu.getWavelength(), output));
        addRenderableWidget(Button.builder(Wavelength.WHITE.getDisplayName(), button -> select(Wavelength.WHITE))
                .bounds(leftPos + 134, topPos + WAVELENGTH_Y - 1, 57, 18).build());

        updating = true;
        outputBox.setValue(Integer.toString(menu.getOutput()));
        updating = false;
        showWavelength();
    }

    private EditBox addNumberBox(int x, int y, int width, int min, int max, IntConsumer onChanged) {
        EditBox box = new EditBox(font, leftPos + x, topPos + y, width, 16, Component.empty());
        box.setMaxLength(7);
        box.setFilter(text -> text.chars().allMatch(character -> character >= '0' && character <= '9'));
        box.setResponder(text -> {
            int value = text.isEmpty() ? -1 : Integer.parseInt(text);
            boolean valid = value >= min && value <= max;
            box.setTextColor(valid ? VALID_COLOR : INVALID_COLOR);
            if (valid && !updating) onChanged.accept(value);
        });
        return addRenderableWidget(box);
    }

    private void configure(Wavelength wavelength, int output) {
        menu.configure(wavelength, output);
        PacketDistributor.sendToServer(new CreativeLightSourcePayload(menu.containerId, wavelength, output));
    }

    private void select(Wavelength wavelength) {
        if (!wavelength.equals(menu.getWavelength())) configure(wavelength, menu.getOutput());
        showWavelength();
    }

    private void showWavelength() {
        Wavelength wavelength = menu.getWavelength();
        updating = true;
        wavelengthBox.setValue(wavelength.isWhite() ? "" : Integer.toString(wavelength.nanometers()));
        updating = false;
    }

    private boolean isOverSpectrum(double mouseX, double mouseY) {
        return isHovering(SPECTRUM_X, SPECTRUM_Y, SpectrumBar.WIDTH, SpectrumBar.HEIGHT, mouseX, mouseY);
    }

    private void pick(double mouseX) {
        select(Wavelength.of(SpectrumBar.nanometersAt(mouseX - leftPos - SPECTRUM_X)));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isOverSpectrum(mouseX, mouseY)) {
            picking = true;
            pick(mouseX);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (picking) {
            pick(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        picking = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        SpectrumBar.render(guiGraphics, font, leftPos + SPECTRUM_X, topPos + SPECTRUM_Y, List.of(menu.getWavelength()));
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        guiGraphics.drawString(font, Component.translatable("gui.lanthanist.creative_light_source.wavelength"), 10, WAVELENGTH_Y + 4, LABEL_COLOR, false);
        guiGraphics.drawString(font, Component.translatable("gui.lanthanist.creative_light_source.output"), 10, OUTPUT_Y + 4, LABEL_COLOR, false);

        Wavelength wavelength = menu.getWavelength();
        guiGraphics.fill(10, STATUS_Y, 24, STATUS_Y + 14, 0xFF373737);
        guiGraphics.fill(11, STATUS_Y + 1, 23, STATUS_Y + 13, 0xFF000000 | wavelength.color());
        guiGraphics.drawString(font, Component.translatable("gui.lanthanist.creative_light_source.status",
                wavelength.getDisplayName(), wavelength.getBandName()), 29, STATUS_Y + 3, LABEL_COLOR, false);
    }
}
