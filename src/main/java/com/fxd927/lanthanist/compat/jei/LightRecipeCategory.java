package com.fxd927.lanthanist.compat.jei;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.light.LightRequirement;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.recipe.LightRecipe;
import com.fxd927.lanthanist.recipe.LightRecipeType;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;

public class LightRecipeCategory implements IRecipeCategory<RecipeHolder<LightRecipe>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "textures/gui/container/light_decomposer.png");
    private static final int WIDTH = 126;
    private static final int SECOND_RESULT_WIDTH = 30;
    private static final int HEIGHT = 58;
    private static final int LIGHT_X = 4;
    private static final int LIGHT_Y = 4;
    private static final int LIGHT_WIDTH = 12;
    private static final int LIGHT_HEIGHT = 50;
    private static final int TEXT_X = 22;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int ANIMATION_TICKS = 100;

    private final LightRecipeType kind;
    private final Component title;
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated light;
    private final IDrawableAnimated arrow;

    public LightRecipeCategory(IGuiHelper guiHelper, LightRecipeType kind, Component title, ItemLike icon) {
        this.kind = kind;
        this.title = title;
        background = guiHelper.createDrawable(TEXTURE, 14, 14, WIDTH + SECOND_RESULT_WIDTH * (kind.maxResults() - 1), HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(icon));
        IDrawableStatic lightDrawable = guiHelper.createDrawable(TEXTURE, 176, 16, LIGHT_WIDTH, LIGHT_HEIGHT);
        light = guiHelper.createAnimatedDrawable(lightDrawable, ANIMATION_TICKS, IDrawableAnimated.StartDirection.TOP, true);
        IDrawableStatic arrowDrawable = guiHelper.createDrawable(TEXTURE, 176, 0, 22, 16);
        arrow = guiHelper.createAnimatedDrawable(arrowDrawable, ANIMATION_TICKS, IDrawableAnimated.StartDirection.LEFT, false);
    }

    public static RecipeType<RecipeHolder<LightRecipe>> typeOf(LightRecipeType kind) {
        return RecipeType.createFromVanilla(kind.type());
    }

    @Override
    public RecipeType<RecipeHolder<LightRecipe>> getRecipeType() {
        return typeOf(kind);
    }

    @Override
    public Component getTitle() {
        return title;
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
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<LightRecipe> holder, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 42, 21).addItemStacks(Arrays.stream(holder.value().ingredient().getItems())
                .map(stack -> stack.copyWithCount(holder.value().ingredientCount())).toList());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 102, 21).addItemStack(holder.value().result());
        holder.value().secondResult().ifPresent(second -> builder.addSlot(RecipeIngredientRole.OUTPUT, 132, 21).addItemStack(second));
    }

    @Override
    public void draw(RecipeHolder<LightRecipe> holder, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        LightRecipe recipe = holder.value();
        light.draw(guiGraphics, LIGHT_X, LIGHT_Y);
        arrow.draw(guiGraphics, 66, 21);

        Font font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, Component.translatable("jei.lanthanist.light_per_tick", recipe.light().getDisplayName(), recipe.light().lightPerTick()), TEXT_X, 4, TEXT_COLOR, false);
        guiGraphics.drawString(font, Component.translatable("jei.lanthanist.seconds", formatSeconds(recipe.time())), TEXT_X, 47, TEXT_COLOR, false);
    }

    @Override
    public List<Component> getTooltipStrings(RecipeHolder<LightRecipe> holder, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        boolean overLight = mouseX >= LIGHT_X && mouseX < LIGHT_X + LIGHT_WIDTH && mouseY >= LIGHT_Y && mouseY < LIGHT_Y + LIGHT_HEIGHT;
        if (!overLight) return List.of();

        LightRecipe recipe = holder.value();
        LightRequirement light = recipe.light();
        long total = (long) light.lightPerTick() * recipe.time();
        Component required = Component.translatable("jei.lanthanist.light_total", light.getDisplayName(), total);
        if (light.exact()) return List.of(required, Component.translatable("jei.lanthanist.exact_only"));
        if (light.costOf(Wavelength.WHITE) == light.lightPerTick()) return List.of(required);
        return List.of(required, Component.translatable("jei.lanthanist.light_total_alternative", Wavelength.WHITE.getDisplayName(), total * Wavelength.WHITE_COST));
    }

    private static String formatSeconds(int ticks) {
        return ticks % 20 == 0 ? Integer.toString(ticks / 20) : Float.toString(ticks / 20.0F);
    }
}
