package com.fxd927.lanthanist.datagen;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.light.LightRequirement;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.recipe.LightRecipe;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import com.fxd927.lanthanist.registries.LanthanistItems;
import com.fxd927.lanthanist.registries.LanthanistMetals;
import com.fxd927.lanthanist.registries.LanthanistRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class LanthanistRecipeProvider extends RecipeProvider {
    private static final Map<Character, Ingredient> KEYS = Map.ofEntries(
            Map.entry('A', Ingredient.of(LanthanistItems.LIGHT_PRESSURE_ELEMENT)),
            Map.entry('B', Ingredient.of(Items.IRON_BLOCK)),
            Map.entry('C', Ingredient.of(Items.CHEST)),
            Map.entry('D', Ingredient.of(LanthanistMetals.DYSPROSIUM.ingot())),
            Map.entry('E', Ingredient.of(LanthanistMetals.ERBIUM.ingot())),
            Map.entry('F', Ingredient.of(LanthanistBlocks.QUARTZ_GLASS_OPTICAL_FIBER)),
            Map.entry('G', Ingredient.of(Items.GLASS)),
            Map.entry('H', Ingredient.of(LanthanistMetals.CERIUM.nugget())),
            Map.entry('I', Ingredient.of(Items.IRON_INGOT)),
            Map.entry('K', Ingredient.of(LanthanistMetals.DYSPROSIUM.block())),
            Map.entry('L', Ingredient.of(LanthanistMetals.LANTHANUM.ingot())),
            Map.entry('N', Ingredient.of(LanthanistMetals.LANTHANUM.nugget())),
            Map.entry('O', Ingredient.of(ItemTags.COALS)),
            Map.entry('P', Ingredient.of(LanthanistItems.PHOTOTHERMAL_ELEMENT)),
            Map.entry('Q', Ingredient.of(LanthanistBlocks.QUARTZ_GLASS)),
            Map.entry('R', Ingredient.of(Items.REDSTONE)),
            Map.entry('S', Ingredient.of(Items.FURNACE)),
            Map.entry('T', Ingredient.of(LanthanistItems.PRISM)),
            Map.entry('U', Ingredient.of(Items.COPPER_INGOT)),
            Map.entry('X', Ingredient.of(LanthanistMetals.YTTRIUM.ingot())),
            Map.entry('Y', Ingredient.of(Items.GOLD_INGOT)),
            Map.entry('Z', Ingredient.of(LanthanistMetals.CERIUM.ingot()))
    );

    public LanthanistRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        for (LanthanistMetals metal : LanthanistMetals.values()) {
            storage(output, metal.ingot(), metal.block(), metal.id() + "_block", metal.id() + "_ingot_from_block");
            storage(output, metal.nugget(), metal.ingot(), metal.id() + "_ingot_from_nuggets", metal.id() + "_nugget");
            smelting(output, metal.dust(), metal.ingot(), 0.0F, 200);
            blasting(output, metal.dust(), metal.ingot(), 0.0F, 100);
        }
        storage(output, LanthanistItems.RAW_RARE_EARTH, LanthanistBlocks.RAW_RARE_EARTH_BLOCK, "raw_rare-earth_block", "raw_rare-earth");

        ItemLike dysprosium = LanthanistMetals.DYSPROSIUM.ingot();
        ItemLike lanthanum = LanthanistMetals.LANTHANUM.ingot();
        ItemLike lanthanumDust = LanthanistMetals.LANTHANUM.dust();
        shaped(output, LanthanistBlocks.SUN_ABSORBER, 1, dysprosium, "GGG", "DDD", "III");
        shaped(output, LanthanistBlocks.LIGHT_ACCUMULATOR_BLOCK, 1, dysprosium, "III", "GKG", "III");
        shaped(output, LanthanistBlocks.QUARTZ_GLASS_OPTICAL_FIBER, 4, LanthanistBlocks.QUARTZ_GLASS, "QQQ");
        shaped(output, LanthanistBlocks.ERBIUM_OPTICAL_FIBER, 8, LanthanistMetals.ERBIUM.ingot(), "FFF", "FEF", "FFF");
        shaped(output, LanthanistBlocks.LIGHT_METER, 1, LanthanistBlocks.QUARTZ_GLASS_OPTICAL_FIBER, "IQI", "RFR", "III");
        shaped(output, LanthanistBlocks.LIGHT_DECOMPOSER, 1, dysprosium, "IGI", "DSD", "IFI");
        shaped(output, LanthanistBlocks.BASIC_MACHINE_CASING_BLOCK, 1, lanthanum, "LLL", "LBL", "LLL");
        shaped(output, LanthanistItems.PHOTOTHERMAL_ELEMENT, 1, Items.COPPER_INGOT, "GGG", "OOO", "UUU");
        shaped(output, LanthanistItems.HEATING_PANEL, 1, lanthanum, "INI", "NPN", "INI");
        shaped(output, LanthanistItems.LIGHT_PRESSURE_ELEMENT, 1, LanthanistMetals.YTTRIUM.ingot(), "GZG", "YXY", "III");
        shaped(output, LanthanistItems.PRISM, 1, lanthanum, " G ", "GLG", "GGG");
        shaped(output, LanthanistItems.SPECTROSCOPY_PANEL, 1, LanthanistItems.PRISM, "INI", "NTN", "INI");
        shaped(output, LanthanistItems.LIGHT_INPUT_PANEL, 1, lanthanum, " N ", "IDI", " I ");
        shaped(output, LanthanistItems.LIGHT_OUTPUT_PANEL, 1, lanthanum, " I ", "IDI", " N ");
        shaped(output, LanthanistItems.ITEM_INPUT_PANEL, 1, lanthanum, " N ", "ICI", " I ");
        shaped(output, LanthanistItems.ITEM_OUTPUT_PANEL, 1, lanthanum, " I ", "ICI", " N ");

        smelting(output, Items.QUARTZ, LanthanistBlocks.QUARTZ_GLASS, 0.1F, 200);

        List<ItemLike> rareEarths = List.of(LanthanistItems.RAW_RARE_EARTH, LanthanistBlocks.RARE_EARTH_ORE, LanthanistBlocks.DEEPSLATE_RARE_EARTH_ORE);
        LightRequirement anyLight = LightRequirement.any(4);
        for (ItemLike ore : rareEarths) {
            smelting(output, ore, dysprosium, 1.0F, 200);
            blasting(output, ore, dysprosium, 1.0F, 100);
        }

        Ingredient rareEarth = Ingredient.of(LanthanistItems.RAW_RARE_EARTH);
        lightDecomposing(output, "lanthanum_dust_from_light_decomposing_raw_rare-earth", rareEarth, LanthanistMetals.DYSPROSIUM.dust().toStack(), new ItemStack(lanthanumDust), anyLight, 200);
        Map<LanthanistMetals, Integer> wavelengths = Map.of(LanthanistMetals.YTTRIUM, 648, LanthanistMetals.NEODYMIUM, 625, LanthanistMetals.CERIUM, 602, LanthanistMetals.SAMARIUM, 558);
        wavelengths.forEach((metal, nanometers) -> lightDecomposing(output, metal.id() + "_dust_from_light_decomposing_raw_rare-earth", rareEarth,
                LanthanistMetals.DYSPROSIUM.dust().toStack(), metal.dust().toStack(), LightRequirement.exactly(Wavelength.of(nanometers), 1), 200));
        lightDecomposing(output, "dysprosium_dust_from_light_decomposing_raw_rare-earth", rareEarth, LanthanistMetals.DYSPROSIUM.dust(), 2, LightRequirement.exactly(Wavelength.of(580), 1), 200);
        lightDecomposing(output, "lanthanum_dust_from_light_decomposing_raw_rare-earth_535", rareEarth, LanthanistMetals.DYSPROSIUM.dust().toStack(), new ItemStack(lanthanumDust, 2), LightRequirement.exactly(Wavelength.of(535), 1), 200);
        bleaching(output);

        grinding(output);
        compressing(output);
    }

    private static void compressing(RecipeOutput output) {
        shaped(output, LanthanistItems.COMPRESSION_PANEL, 1, LanthanistItems.LIGHT_PRESSURE_ELEMENT, "IHI", "HAH", "IHI");

        compressing(output, Items.SNOW_BLOCK, 1, Items.ICE, 1, 100);
        compressing(output, Items.ICE, 4, Items.PACKED_ICE, 1, 100);
        compressing(output, Items.PACKED_ICE, 4, Items.BLUE_ICE, 1, 100);
        compressing(output, Items.STONE, 1, Items.DEEPSLATE, 1, 100);
        compressing(output, Items.SUGAR_CANE, 1, Items.PAPER, 2, 100);
        compressing(output, Items.ROTTEN_FLESH, 4, Items.LEATHER, 1, 100);
        compressing(output, Items.MUD, 1, Items.CLAY, 1, 100);
        compressing(output, Items.COBBLESTONE, 1, Items.STONE, 1, 100);
        compressing(output, Items.GRAVEL, 4, Items.COBBLESTONE, 1, 100);
        compressing(output, Items.WHEAT, 1, Items.BREAD, 1, 100);
        compressing(output, "dirt_from_compressing_leaves", Ingredient.of(ItemTags.LEAVES), 8, Items.DIRT, 1, 100);
        compressing(output, "calcite_from_compressing_dead_coral_block", Ingredient.of(Items.DEAD_TUBE_CORAL_BLOCK, Items.DEAD_BRAIN_CORAL_BLOCK, Items.DEAD_BUBBLE_CORAL_BLOCK,
                Items.DEAD_FIRE_CORAL_BLOCK, Items.DEAD_HORN_CORAL_BLOCK), 1, Items.CALCITE, 1, 100);
    }

    private static void compressing(RecipeOutput output, ItemLike ingredient, int ingredientCount, ItemLike result, int count, int time) {
        compressing(output, conversionId(result, "compressing", ingredient).getPath(), Ingredient.of(ingredient), ingredientCount, result, count, time);
    }

    private static void compressing(RecipeOutput output, String name, Ingredient ingredient, int ingredientCount, ItemLike result, int count, int time) {
        output.accept(id(name), new LightRecipe(LanthanistRecipes.COMPRESSING, ingredient, ingredientCount, LightRequirement.any(300), time, new ItemStack(result, count)), null);
    }

    private static void grinding(RecipeOutput output) {
        shaped(output, LanthanistItems.ROTATION_PANEL, 1, LanthanistItems.LIGHT_PRESSURE_ELEMENT, "INI", "NAN", "INI");

        for (LanthanistMetals metal : LanthanistMetals.values()) grinding(output, metal.ingot(), metal.dust(), 1, 100);
        grinding(output, Items.COBBLESTONE, Items.GRAVEL, 1, 100);
        grinding(output, Items.GRAVEL, Items.SAND, 1, 100);
        grinding(output, Items.BONE, Items.BONE_MEAL, 6, 100);
        grinding(output, Items.BLAZE_ROD, Items.BLAZE_POWDER, 4, 100);
        grinding(output, Items.GLOWSTONE, Items.GLOWSTONE_DUST, 4, 100);
        grinding(output, Items.QUARTZ_BLOCK, Items.QUARTZ, 4, 100);
        grinding(output, Items.SUGAR_CANE, Items.SUGAR, 2, 100);
        grinding(output, Items.AMETHYST_BLOCK, Items.AMETHYST_SHARD, 4, 100);
        grinding(output, Items.NETHER_WART_BLOCK, Items.NETHER_WART, 9, 100);
        grinding(output, Items.BREEZE_ROD, Items.WIND_CHARGE, 8, 100);
        grinding(output, Items.SANDSTONE, Items.SAND, 4, 100);
        grinding(output, Items.RED_SANDSTONE, Items.RED_SAND, 4, 100);
        grinding(output, Items.BRICKS, Items.BRICK, 4, 100);
        grinding(output, Items.NETHER_BRICKS, Items.NETHER_BRICK, 4, 100);
        grinding(output, Items.STONE, Items.COBBLESTONE, 1, 100);
        grinding(output, Items.DEEPSLATE, Items.COBBLED_DEEPSLATE, 1, 100);
        grinding(output, Items.GLASS, Items.SAND, 1, 100);
        grinding(output, "string_from_grinding_wool", Ingredient.of(ItemTags.WOOL), Items.STRING, 4, 100);

        dyes(output, Items.YELLOW_DYE, 2, Items.DANDELION);
        dyes(output, Items.YELLOW_DYE, 4, Items.SUNFLOWER);
        dyes(output, Items.RED_DYE, 2, Items.POPPY, Items.RED_TULIP, Items.BEETROOT);
        dyes(output, Items.RED_DYE, 4, Items.ROSE_BUSH);
        dyes(output, Items.LIGHT_BLUE_DYE, 2, Items.BLUE_ORCHID);
        dyes(output, Items.MAGENTA_DYE, 2, Items.ALLIUM);
        dyes(output, Items.MAGENTA_DYE, 4, Items.LILAC);
        dyes(output, Items.LIGHT_GRAY_DYE, 2, Items.AZURE_BLUET, Items.WHITE_TULIP, Items.OXEYE_DAISY);
        dyes(output, Items.ORANGE_DYE, 2, Items.ORANGE_TULIP, Items.TORCHFLOWER);
        dyes(output, Items.PINK_DYE, 2, Items.PINK_TULIP, Items.PINK_PETALS);
        dyes(output, Items.PINK_DYE, 4, Items.PEONY);
        dyes(output, Items.BLUE_DYE, 2, Items.CORNFLOWER, Items.LAPIS_LAZULI);
        dyes(output, Items.WHITE_DYE, 2, Items.LILY_OF_THE_VALLEY, Items.BONE_MEAL);
        dyes(output, Items.BLACK_DYE, 2, Items.WITHER_ROSE, Items.INK_SAC);
        dyes(output, Items.CYAN_DYE, 4, Items.PITCHER_PLANT);
        dyes(output, Items.BROWN_DYE, 2, Items.COCOA_BEANS);
    }

    private static void dyes(RecipeOutput output, ItemLike dye, int count, ItemLike... ingredients) {
        for (ItemLike ingredient : ingredients) grinding(output, ingredient, dye, count, 100);
    }

    private static void grinding(RecipeOutput output, ItemLike ingredient, ItemLike result, int count, int time) {
        grinding(output, conversionId(result, "grinding", ingredient).getPath(), Ingredient.of(ingredient), result, count, time);
    }

    private static void grinding(RecipeOutput output, String name, Ingredient ingredient, ItemLike result, int count, int time) {
        output.accept(id(name), new LightRecipe(LanthanistRecipes.GRINDING, ingredient, LightRequirement.any(300), time, new ItemStack(result, count)), null);
    }

    private static void bleaching(RecipeOutput output) {
        LightRequirement anyLight = LightRequirement.any(4);
        LightRequirement ultraviolet = LightRequirement.of(Wavelength.of(260), 1);
        lightDecomposing(output, "white_wool_from_light_decomposing_colored_wool", coloredItems("wool"), Items.WHITE_WOOL, 1, anyLight, 100);
        lightDecomposing(output, "white_carpet_from_light_decomposing_colored_carpet", coloredItems("carpet"), Items.WHITE_CARPET, 1, anyLight, 100);

        Map<ItemLike, ItemLike> corals = Map.of(
                Items.TUBE_CORAL_BLOCK, Items.DEAD_TUBE_CORAL_BLOCK,
                Items.BRAIN_CORAL_BLOCK, Items.DEAD_BRAIN_CORAL_BLOCK,
                Items.BUBBLE_CORAL_BLOCK, Items.DEAD_BUBBLE_CORAL_BLOCK,
                Items.FIRE_CORAL_BLOCK, Items.DEAD_FIRE_CORAL_BLOCK,
                Items.HORN_CORAL_BLOCK, Items.DEAD_HORN_CORAL_BLOCK
        );
        corals.forEach((coral, dead) -> lightDecomposing(output, coral, dead, 1, anyLight, 100));

        Map<ItemLike, ItemLike> sterilized = Map.ofEntries(
                Map.entry(Items.POISONOUS_POTATO, Items.POTATO),
                Map.entry(Items.MOSSY_COBBLESTONE, Items.COBBLESTONE),
                Map.entry(Items.MOSSY_COBBLESTONE_STAIRS, Items.COBBLESTONE_STAIRS),
                Map.entry(Items.MOSSY_COBBLESTONE_SLAB, Items.COBBLESTONE_SLAB),
                Map.entry(Items.MOSSY_COBBLESTONE_WALL, Items.COBBLESTONE_WALL),
                Map.entry(Items.MOSSY_STONE_BRICKS, Items.STONE_BRICKS),
                Map.entry(Items.MOSSY_STONE_BRICK_STAIRS, Items.STONE_BRICK_STAIRS),
                Map.entry(Items.MOSSY_STONE_BRICK_SLAB, Items.STONE_BRICK_SLAB),
                Map.entry(Items.MOSSY_STONE_BRICK_WALL, Items.STONE_BRICK_WALL),
                Map.entry(Items.INFESTED_STONE, Items.STONE),
                Map.entry(Items.INFESTED_COBBLESTONE, Items.COBBLESTONE),
                Map.entry(Items.INFESTED_STONE_BRICKS, Items.STONE_BRICKS),
                Map.entry(Items.INFESTED_MOSSY_STONE_BRICKS, Items.MOSSY_STONE_BRICKS),
                Map.entry(Items.INFESTED_CRACKED_STONE_BRICKS, Items.CRACKED_STONE_BRICKS),
                Map.entry(Items.INFESTED_CHISELED_STONE_BRICKS, Items.CHISELED_STONE_BRICKS),
                Map.entry(Items.INFESTED_DEEPSLATE, Items.DEEPSLATE)
        );
        sterilized.forEach((dirty, clean) -> lightDecomposing(output, dirty, clean, 1, ultraviolet, 100));
    }

    private static Ingredient coloredItems(String suffix) {
        return Ingredient.of(Arrays.stream(DyeColor.values())
                .filter(color -> color != DyeColor.WHITE)
                .map(color -> new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(color.getName() + "_" + suffix)))));
    }

    private static void storage(RecipeOutput output, ItemLike small, ItemLike large, String packName, String unpackName) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, large)
                .pattern("###").pattern("###").pattern("###")
                .define('#', small)
                .unlockedBy(getHasName(small), has(small))
                .save(output, id(packName));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, small, 9)
                .requires(large)
                .unlockedBy(getHasName(large), has(large))
                .save(output, id(unpackName));
    }

    private static void shaped(RecipeOutput output, ItemLike result, int count, ItemLike unlock, String... rows) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result, count);
        for (String row : rows) builder.pattern(row);
        String.join("", rows).chars().distinct().filter(key -> key != ' ')
                .forEach(key -> builder.define((char) key, KEYS.get((char) key)));
        builder.unlockedBy(getHasName(unlock), has(unlock)).save(output);
    }

    private static void smelting(RecipeOutput output, ItemLike ingredient, ItemLike result, float experience, int time) {
        cooking(output, SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), RecipeCategory.MISC, result, experience, time), "smelting", ingredient, result);
    }

    private static void blasting(RecipeOutput output, ItemLike ingredient, ItemLike result, float experience, int time) {
        cooking(output, SimpleCookingRecipeBuilder.blasting(Ingredient.of(ingredient), RecipeCategory.MISC, result, experience, time), "blasting", ingredient, result);
    }

    private static void cooking(RecipeOutput output, SimpleCookingRecipeBuilder builder, String method, ItemLike ingredient, ItemLike result) {
        builder.group(getItemName(result))
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(output, conversionId(result, method, ingredient));
    }

    private static void lightDecomposing(RecipeOutput output, ItemLike ingredient, ItemLike result, int count, LightRequirement light, int time) {
        lightDecomposing(output, conversionId(result, "light_decomposing", ingredient).getPath(), Ingredient.of(ingredient), result, count, light, time);
    }

    private static void lightDecomposing(RecipeOutput output, String name, Ingredient ingredient, ItemLike result, int count, LightRequirement light, int time) {
        output.accept(id(name), new LightRecipe(LanthanistRecipes.LIGHT_DECOMPOSING, ingredient, light, time, new ItemStack(result, count)), null);
    }

    private static void lightDecomposing(RecipeOutput output, String name, Ingredient ingredient, ItemStack result, ItemStack secondResult, LightRequirement light, int time) {
        output.accept(id(name), new LightRecipe(LanthanistRecipes.LIGHT_DECOMPOSING, ingredient, light, time, result, secondResult), null);
    }

    private static ResourceLocation conversionId(ItemLike result, String method, ItemLike ingredient) {
        return id(getItemName(result) + "_from_" + method + "_" + getItemName(ingredient));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, path);
    }
}
