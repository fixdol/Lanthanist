package com.fxd927.lanthanist.compat.jei;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.block.blockentity.LightDecomposerBlockEntity;
import com.fxd927.lanthanist.client.screen.LightDecomposerScreen;
import com.fxd927.lanthanist.light.LightSplit;
import com.fxd927.lanthanist.menu.LightDecomposerMenu;
import com.fxd927.lanthanist.recipe.LightRecipeType;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import com.fxd927.lanthanist.registries.LanthanistItems;
import com.fxd927.lanthanist.registries.LanthanistMenuTypes;
import com.fxd927.lanthanist.registries.LanthanistRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class LanthanistJeiPlugin implements IModPlugin {
    private static final int PLAYER_SLOT_COUNT = 36;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new LightRecipeCategory(guiHelper, LanthanistRecipes.LIGHT_DECOMPOSING, LanthanistBlocks.LIGHT_DECOMPOSER.get().getName(), LanthanistBlocks.LIGHT_DECOMPOSER));
        registration.addRecipeCategories(new SpectroscopyCategory(guiHelper));
        registration.addRecipeCategories(new LightRecipeCategory(guiHelper, LanthanistRecipes.GRINDING, Component.translatable("jei.lanthanist.grinding"), LanthanistItems.ROTATION_PANEL));
        registration.addRecipeCategories(new LightRecipeCategory(guiHelper, LanthanistRecipes.COMPRESSING, Component.translatable("jei.lanthanist.compressing"), LanthanistItems.COMPRESSION_PANEL));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(SpectroscopyCategory.TYPE, LightSplit.ALL);

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        addRecipes(registration, LanthanistRecipes.LIGHT_DECOMPOSING, level);
        addRecipes(registration, LanthanistRecipes.GRINDING, level);
        addRecipes(registration, LanthanistRecipes.COMPRESSING, level);
    }

    private static void addRecipes(IRecipeRegistration registration, LightRecipeType kind, ClientLevel level) {
        registration.addRecipes(LightRecipeCategory.typeOf(kind), kind.all(level));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(LanthanistBlocks.LIGHT_DECOMPOSER.get()), LightRecipeCategory.typeOf(LanthanistRecipes.LIGHT_DECOMPOSING));
        registration.addRecipeCatalyst(new ItemStack(LanthanistItems.ROTATION_PANEL.get()), LightRecipeCategory.typeOf(LanthanistRecipes.GRINDING));
        registration.addRecipeCatalyst(new ItemStack(LanthanistItems.COMPRESSION_PANEL.get()), LightRecipeCategory.typeOf(LanthanistRecipes.COMPRESSING));
        registration.addRecipeCatalyst(new ItemStack(LanthanistItems.HEATING_PANEL.get()), RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(new ItemStack(LanthanistItems.SPECTROSCOPY_PANEL.get()), SpectroscopyCategory.TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(LightDecomposerScreen.class, 80, 35, 22, 16, LightRecipeCategory.typeOf(LanthanistRecipes.LIGHT_DECOMPOSING));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(LightDecomposerMenu.class, LanthanistMenuTypes.LIGHT_DECOMPOSER.get(), LightRecipeCategory.typeOf(LanthanistRecipes.LIGHT_DECOMPOSING),
                LightDecomposerBlockEntity.INPUT_SLOT, 1, LightDecomposerBlockEntity.SLOT_COUNT, PLAYER_SLOT_COUNT);
    }
}
