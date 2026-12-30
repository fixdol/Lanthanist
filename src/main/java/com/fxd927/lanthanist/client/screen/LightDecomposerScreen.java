package com.fxd927.lanthanist.client.screen;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.block.blockentity.LightDecomposerBlockEntity;
import com.fxd927.lanthanist.menu.LightDecomposerMenu;
import com.fxd927.lanthanist.recipe.LightRecipe;
import com.fxd927.lanthanist.registries.LanthanistRecipes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class LightDecomposerScreen extends AbstractContainerScreen<LightDecomposerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "textures/gui/container/light_decomposer.png");
    private static final int LIGHT_X = 18;
    private static final int LIGHT_Y = 18;
    private static final int LIGHT_WIDTH = 12;
    private static final int LIGHT_HEIGHT = 50;
    private static final int TEXT_X = 36;
    private static final int CURRENT_LIGHT_Y = 19;
    private static final int REQUIRED_LIGHT_Y = 60;
    private static final int TEXT_COLOR = 0x404040;
    private static final int WRONG_COLOR = 0xC03030;
    private static final int ARROW_X = 80;
    private static final int ARROW_Y = 35;
    private static final int ARROW_WIDTH = 22;
    private static final int ARROW_HEIGHT = 16;

    public LightDecomposerScreen(LightDecomposerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int light = menu.getScaledLight(LIGHT_HEIGHT);
        if (light > 0) {
            int left = leftPos + LIGHT_X;
            int bottom = topPos + LIGHT_Y + LIGHT_HEIGHT;
            guiGraphics.fill(left, bottom - light, left + LIGHT_WIDTH, bottom, 0xFF000000 | menu.getWavelength().color());
        }
        int progress = menu.getScaledProgress(ARROW_WIDTH);
        if (progress > 0) {
            guiGraphics.blit(TEXTURE, leftPos + ARROW_X, topPos + ARROW_Y, imageWidth, 0, progress, ARROW_HEIGHT);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.drawString(font, Component.translatable("gui.lanthanist.current_light", getLightName()), TEXT_X, CURRENT_LIGHT_Y, TEXT_COLOR, false);

        ItemStack input = menu.getSlot(LightDecomposerBlockEntity.INPUT_SLOT).getItem();
        LightRecipe recipe = LanthanistRecipes.LIGHT_DECOMPOSING.find(minecraft.level, input, menu.getWavelength());
        if (recipe == null) recipe = LanthanistRecipes.LIGHT_DECOMPOSING.find(minecraft.level, input);
        if (recipe == null) return;
        boolean usable = menu.getLight() <= 0 || recipe.light().accepts(menu.getWavelength());
        guiGraphics.drawString(font, Component.translatable("gui.lanthanist.required_light", recipe.light().getDisplayName()), TEXT_X, REQUIRED_LIGHT_Y, usable ? TEXT_COLOR : WRONG_COLOR, false);
    }

    private Component getLightName() {
        return menu.getLight() > 0 ? menu.getWavelength().getDisplayName() : Component.translatable("gui.lanthanist.no_light");
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        if (isHovering(LIGHT_X, LIGHT_Y, LIGHT_WIDTH, LIGHT_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(getLightName(),
                    Component.translatable("message.lanthanist.light.total", menu.getLight(), menu.getCapacity())), mouseX, mouseY);
        }
    }
}
