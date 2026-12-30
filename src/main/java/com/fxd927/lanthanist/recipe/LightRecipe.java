package com.fxd927.lanthanist.recipe;

import com.fxd927.lanthanist.light.LightRequirement;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public record LightRecipe(LightRecipeType kind, Ingredient ingredient, ItemStack result, LightRequirement light, int time) implements Recipe<SingleRecipeInput> {
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return kind.serializer();
    }

    @Override
    public RecipeType<?> getType() {
        return kind.type();
    }

    public static class Serializer implements RecipeSerializer<LightRecipe> {
        private final MapCodec<LightRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, LightRecipe> streamCodec;

        public Serializer(LightRecipeType kind) {
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(LightRecipe::ingredient),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(LightRecipe::result),
                    LightRequirement.CODEC.forGetter(LightRecipe::light),
                    ExtraCodecs.POSITIVE_INT.fieldOf("time").forGetter(LightRecipe::time)
            ).apply(instance, (ingredient, result, light, time) -> new LightRecipe(kind, ingredient, result, light, time)));
            this.streamCodec = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, LightRecipe::ingredient,
                    ItemStack.STREAM_CODEC, LightRecipe::result,
                    LightRequirement.STREAM_CODEC, LightRecipe::light,
                    ByteBufCodecs.VAR_INT, LightRecipe::time,
                    (ingredient, result, light, time) -> new LightRecipe(kind, ingredient, result, light, time)
            );
        }

        @Override
        public MapCodec<LightRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LightRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
