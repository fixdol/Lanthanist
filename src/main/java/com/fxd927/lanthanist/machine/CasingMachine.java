package com.fxd927.lanthanist.machine;

import com.fxd927.lanthanist.light.LightRequirement;
import com.fxd927.lanthanist.panel.PanelType;
import com.fxd927.lanthanist.recipe.LightRecipe;
import com.fxd927.lanthanist.registries.LanthanistRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

public enum CasingMachine {
    SMELTER(PanelType.HEATING) {
        private static final LightRequirement LIGHT = LightRequirement.any(4);

        @Override
        @Nullable
        public Process find(Level level, ItemStack stack) {
            SingleRecipeInput input = new SingleRecipeInput(stack);
            return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(holder -> new Process(1, holder.value().assemble(input, level.registryAccess()), holder.value().getCookingTime(), LIGHT))
                    .orElse(null);
        }
    },
    GRINDER(PanelType.ROTATION) {
        @Override
        @Nullable
        public Process find(Level level, ItemStack stack) {
            return processOf(LanthanistRecipes.GRINDING.find(level, stack));
        }
    },
    PRESS(PanelType.COMPRESSION) {
        @Override
        @Nullable
        public Process find(Level level, ItemStack stack) {
            return processOf(LanthanistRecipes.COMPRESSING.find(level, stack));
        }
    },
    SPECTROSCOPE(PanelType.SPECTROSCOPY) {
        @Override
        @Nullable
        public Process find(Level level, ItemStack stack) {
            return null;
        }
    };

    public record Process(int ingredientCount, ItemStack result, int time, LightRequirement light) {
    }

    private final Set<PanelType> properties;

    CasingMachine(PanelType first, PanelType... rest) {
        this.properties = EnumSet.of(first, rest);
    }

    @Nullable
    private static Process processOf(@Nullable LightRecipe recipe) {
        return recipe == null ? null : new Process(recipe.ingredientCount(), recipe.result(), recipe.time(), recipe.light());
    }

    @Nullable
    public abstract Process find(Level level, ItemStack stack);

    @Nullable
    public static CasingMachine of(Collection<PanelType> panels) {
        Set<PanelType> properties = EnumSet.noneOf(PanelType.class);
        panels.stream().filter(PanelType::isProperty).forEach(properties::add);
        for (CasingMachine machine : values()) {
            if (machine.properties.equals(properties)) return machine;
        }
        return null;
    }
}
