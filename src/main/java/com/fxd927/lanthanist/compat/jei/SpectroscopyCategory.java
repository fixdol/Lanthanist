package com.fxd927.lanthanist.compat.jei;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.client.screen.SpectrumBar;
import com.fxd927.lanthanist.light.LightSplit;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import com.fxd927.lanthanist.registries.LanthanistItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class SpectroscopyCategory implements IRecipeCategory<LightSplit> {
    public static final RecipeType<LightSplit> TYPE = RecipeType.create(Lanthanist.MODID, "spectroscopy", LightSplit.class);

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "textures/gui/container/light_decomposer.png");
    private static final int WIDTH = 170;
    private static final int HEIGHT = 90;
    private static final int SWATCH_WIDTH = 14;
    private static final int SWATCH_HEIGHT = 16;
    private static final int INPUT_X = 8;
    private static final int CENTER_Y = 25;
    private static final int CASING_X = 38;
    private static final int ARROW_X = 60;
    private static final int OUTPUT_X = 88;
    private static final int OUTPUT_Y = 5;
    private static final int OUTPUT_SPACING = 20;
    private static final int PANEL_X = 74;
    private static final int PANEL_Y = 71;
    private static final int PANEL_SPACING = 20;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int BORDER_COLOR = 0xFF373737;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;

    public SpectroscopyCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        icon = guiHelper.createDrawableItemStack(new ItemStack(LanthanistItems.SPECTROSCOPY_PANEL.get()));
        slot = guiHelper.getSlotDrawable();
        arrow = guiHelper.createDrawable(TEXTURE, 80, 35, 22, 16);
    }

    @Override
    public RecipeType<LightSplit> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.lanthanist.spectroscopy");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LightSplit recipe, IFocusGroup focuses) {
        addSlot(builder, CASING_X, CENTER_Y, new ItemStack(LanthanistBlocks.BASIC_MACHINE_CASING_BLOCK.get()));
        addSlot(builder, PANEL_X, PANEL_Y, new ItemStack(LanthanistItems.LIGHT_INPUT_PANEL.get()));
        addSlot(builder, PANEL_X + PANEL_SPACING, PANEL_Y, new ItemStack(LanthanistItems.SPECTROSCOPY_PANEL.get()));
        addSlot(builder, PANEL_X + PANEL_SPACING * 2, PANEL_Y, new ItemStack(LanthanistItems.LIGHT_OUTPUT_PANEL.get(), recipe.outputs().size()));
    }

    private void addSlot(IRecipeLayoutBuilder builder, int x, int y, ItemStack stack) {
        builder.addSlot(RecipeIngredientRole.CATALYST, x, y).setBackground(slot, -1, -1).addItemStack(stack);
    }

    @Override
    public void draw(LightSplit recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        drawSwatch(guiGraphics, INPUT_X, CENTER_Y, recipe.input());
        guiGraphics.drawString(font, recipe.input().getDisplayName(), INPUT_X, CENTER_Y + 20, TEXT_COLOR, false);
        guiGraphics.drawString(font, Component.translatable("jei.lanthanist.lux", LightSplit.PARTS), INPUT_X, CENTER_Y + 30, TEXT_COLOR, false);
        arrow.draw(guiGraphics, ARROW_X, CENTER_Y);

        for (int i = 0; i < recipe.outputs().size(); i++) {
            Wavelength output = recipe.outputs().get(i);
            int y = OUTPUT_Y + OUTPUT_SPACING * i;
            drawSwatch(guiGraphics, OUTPUT_X, y, output);
            guiGraphics.drawString(font, output.getDisplayName(), OUTPUT_X + SWATCH_WIDTH + 4, y, TEXT_COLOR, false);
            guiGraphics.drawString(font, Component.translatable("jei.lanthanist.lux", 1), OUTPUT_X + SWATCH_WIDTH + 4, y + 9, TEXT_COLOR, false);
        }
        guiGraphics.drawString(font, Component.translatable("jei.lanthanist.spectroscopy.panels"), INPUT_X, PANEL_Y + 4, TEXT_COLOR, false);
    }

    private static void drawSwatch(GuiGraphics guiGraphics, int x, int y, Wavelength wavelength) {
        guiGraphics.fill(x, y, x + SWATCH_WIDTH, y + SWATCH_HEIGHT, BORDER_COLOR);
        SpectrumBar.renderSwatch(guiGraphics, x + 1, y + 1, SWATCH_WIDTH - 2, SWATCH_HEIGHT - 2, wavelength);
    }

    @Override
    public List<Component> getTooltipStrings(LightSplit recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (isOverSwatch(INPUT_X, CENTER_Y, mouseX, mouseY)) return List.of(recipe.input().getDisplayName(), recipe.input().getBandName());
        for (int i = 0; i < recipe.outputs().size(); i++) {
            Wavelength output = recipe.outputs().get(i);
            if (isOverSwatch(OUTPUT_X, OUTPUT_Y + OUTPUT_SPACING * i, mouseX, mouseY)) return List.of(output.getDisplayName(), output.getBandName());
        }
        return List.of();
    }

    private static boolean isOverSwatch(int x, int y, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + SWATCH_WIDTH && mouseY >= y && mouseY < y + SWATCH_HEIGHT;
    }
}
