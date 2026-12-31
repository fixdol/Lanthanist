package com.fxd927.lanthanist.datagen;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.block.CableBlock;
import com.fxd927.lanthanist.block.LightAccumulatorBlock;
import com.fxd927.lanthanist.block.LightDecomposerBlock;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import com.fxd927.lanthanist.registries.LanthanistMetals;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class LanthanistBlockStateProvider extends BlockStateProvider {
    public LanthanistBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Lanthanist.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (LanthanistMetals metal : LanthanistMetals.values()) blockWithItem(metal.block());
        blockWithItem(LanthanistBlocks.RARE_EARTH_ORE);
        blockWithItem(LanthanistBlocks.DEEPSLATE_RARE_EARTH_ORE);
        blockWithItem(LanthanistBlocks.RAW_RARE_EARTH_BLOCK);
        simpleBlockWithItem(LanthanistBlocks.SUN_ABSORBER.get(), models().cubeBottomTop("sun_absorber",
                modLoc("block/sun_absorber_side"),
                modLoc("block/basic_machine_casing"),
                modLoc("block/sun_absorber_top")));
        blockWithItem(LanthanistBlocks.CREATIVE_LIGHT_SOURCE);

        simpleBlockWithItem(LanthanistBlocks.QUARTZ_GLASS.get(), models().cubeAll("quartz_glass", modLoc("block/quartz_glass")).renderType("cutout"));
        simpleBlockWithItem(LanthanistBlocks.CONVEX_LENS.get(), models().getExistingFile(modLoc("block/convex_lens")));
        fiber(LanthanistBlocks.QUARTZ_GLASS_OPTICAL_FIBER);
        fiber(LanthanistBlocks.ERBIUM_OPTICAL_FIBER);

        ModelFile accumulator = models().cubeBottomTop("light_accumulator",
                modLoc("block/light_accumulator_side"),
                modLoc("block/light_accumulator_side"),
                modLoc("block/light_accumulator_front"));
        ModelFile accumulatorOn = models().withExistingParent("light_accumulator_on", modLoc("block/glowing_window"))
                .texture("side", modLoc("block/light_accumulator_side_on"))
                .texture("front", modLoc("block/light_accumulator_front_on"))
                .texture("side_glow", modLoc("block/light_accumulator_side_glow"))
                .texture("front_glow", modLoc("block/light_accumulator_front_glow"));
        directionalBlock(LanthanistBlocks.LIGHT_ACCUMULATOR_BLOCK.get(),
                state -> state.getValue(LightAccumulatorBlock.LIT) ? accumulatorOn : accumulator);
        simpleBlockItem(LanthanistBlocks.LIGHT_ACCUMULATOR_BLOCK.get(), accumulator);

        ModelFile meter = models().orientable("light_meter", modLoc("block/light_decomposer_side"), modLoc("block/light_meter_front"), modLoc("block/basic_machine_casing"));
        horizontalBlock(LanthanistBlocks.LIGHT_METER.get(), meter);
        simpleBlockItem(LanthanistBlocks.LIGHT_METER.get(), meter);

        ModelFile decomposer = decomposerModel("light_decomposer", "block/light_decomposer_front");
        ModelFile decomposerOn = decomposerModel("light_decomposer_on", "block/light_decomposer_front_on");
        horizontalBlock(LanthanistBlocks.LIGHT_DECOMPOSER.get(),
                state -> state.getValue(LightDecomposerBlock.LIT) ? decomposerOn : decomposer);
        simpleBlockItem(LanthanistBlocks.LIGHT_DECOMPOSER.get(), decomposer);
    }

    private void fiber(DeferredBlock<?> fiber) {
        String name = fiber.getId().getPath();
        ResourceLocation texture = modLoc("block/" + name);
        ModelFile core = models().withExistingParent(name, modLoc("block/optical_fiber")).texture("0", texture);
        ModelFile connector = models().withExistingParent(name + "_connector", modLoc("block/optical_fiber_connector")).texture("0", texture);
        itemModels().withExistingParent(name, modLoc("item/optical_fiber")).texture("0", texture);

        MultiPartBlockStateBuilder builder = getMultipartBuilder(fiber.get()).part().modelFile(core).addModel().end();
        for (Direction direction : Direction.values()) {
            int x = direction == Direction.UP ? 270 : direction == Direction.DOWN ? 90 : 0;
            int y = direction.getAxis().isHorizontal() ? ((int) direction.toYRot() + 180) % 360 : 0;
            builder.part().modelFile(connector).rotationX(x).rotationY(y).addModel()
                    .condition(CableBlock.getProperty(direction), true).end();
        }
    }

    private ModelFile decomposerModel(String name, String front) {
        return models().orientable(name, modLoc("block/light_decomposer_side"), modLoc(front), modLoc("block/light_decomposer_top"));
    }

    private void blockWithItem(DeferredBlock<?> deferredBlock) {
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }
}
