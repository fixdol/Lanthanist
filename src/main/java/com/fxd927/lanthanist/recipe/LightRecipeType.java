package com.fxd927.lanthanist.recipe;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.light.Wavelength;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

public final class LightRecipeType {
    private final int maxResults;
    private final Supplier<RecipeType<LightRecipe>> type;
    private final Supplier<RecipeSerializer<LightRecipe>> serializer;

    public LightRecipeType(String name, int maxResults, DeferredRegister<RecipeType<?>> types, DeferredRegister<RecipeSerializer<?>> serializers) {
        this.maxResults = maxResults;
        this.type = types.register(name, () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, name)));
        this.serializer = serializers.register(name, () -> new LightRecipe.Serializer(this));
    }

    public int maxResults() {
        return maxResults;
    }

    DataResult<LightRecipe> validate(LightRecipe recipe) {
        return recipe.results().size() <= maxResults
                ? DataResult.success(recipe)
                : DataResult.error(() -> "This recipe type allows at most " + maxResults + " result(s)");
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

    public List<LightRecipe> findAll(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) return List.of();
        return level.getRecipeManager().getRecipesFor(type(), new SingleRecipeInput(stack), level).stream().map(RecipeHolder::value).toList();
    }

    @Nullable
    public LightRecipe find(@Nullable Level level, ItemStack stack, Wavelength supplied) {
        return findAll(level, stack).stream()
                .filter(recipe -> recipe.light().accepts(supplied))
                .min(Comparator.comparingInt(recipe -> recipe.light().costOf(supplied)))
                .orElse(null);
    }

    public List<RecipeHolder<LightRecipe>> all(Level level) {
        return level.getRecipeManager().getAllRecipesFor(type());
    }
}
