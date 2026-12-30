package com.fxd927.lanthanist.recipe;

import com.fxd927.lanthanist.Lanthanist;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public final class LightRecipeType {
    private final Supplier<RecipeType<LightRecipe>> type;
    private final Supplier<RecipeSerializer<LightRecipe>> serializer;

    public LightRecipeType(String name, DeferredRegister<RecipeType<?>> types, DeferredRegister<RecipeSerializer<?>> serializers) {
        this.type = types.register(name, () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, name)));
        this.serializer = serializers.register(name, () -> new LightRecipe.Serializer(this));
    }

    public RecipeType<LightRecipe> type() {
        return type.get();
    }

    public RecipeSerializer<LightRecipe> serializer() {
        return serializer.get();
    }

    @Nullable
    public LightRecipe find(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) return null;
        return level.getRecipeManager().getRecipeFor(type(), new SingleRecipeInput(stack), level).map(RecipeHolder::value).orElse(null);
    }

    public List<RecipeHolder<LightRecipe>> all(Level level) {
        return level.getRecipeManager().getAllRecipesFor(type());
    }
}
