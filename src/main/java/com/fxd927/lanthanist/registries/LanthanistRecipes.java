package com.fxd927.lanthanist.registries;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.recipe.LightRecipeType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredRegister;

public class LanthanistRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Lanthanist.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Lanthanist.MODID);

    public static final LightRecipeType LIGHT_DECOMPOSING = register("light_decomposing");
    public static final LightRecipeType GRINDING = register("grinding");

    private static LightRecipeType register(String name){
        return new LightRecipeType(name, RECIPE_TYPES, RECIPE_SERIALIZERS);
    }

    private LanthanistRecipes(){
    }
}
