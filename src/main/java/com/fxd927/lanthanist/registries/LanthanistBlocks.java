package com.fxd927.lanthanist.registries;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.block.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class LanthanistBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Lanthanist.MODID);

    public static final DeferredBlock<Block> RARE_EARTH_ORE = register("rare-earth_ore", Block::new, mineral(MapColor.STONE, SoundType.STONE, 5.0F));
    public static final DeferredBlock<Block> DEEPSLATE_RARE_EARTH_ORE = register("deepslate_rare-earth_ore", Block::new, mineral(MapColor.DEEPSLATE, SoundType.DEEPSLATE, 6.5F));
    public static final DeferredBlock<Block> RAW_RARE_EARTH_BLOCK = register("raw_rare-earth_block", Block::new, mineral(MapColor.STONE, SoundType.STONE, 5.0F));
    public static final DeferredBlock<SunAbsorberBlock> SUN_ABSORBER = register("sun_absorber", SunAbsorberBlock::new, metal());
    public static final DeferredBlock<LightAccumulatorBlock> LIGHT_ACCUMULATOR_BLOCK = register("light_accumulator", LightAccumulatorBlock::new, metal());
    public static final DeferredBlock<TransparentBlock> QUARTZ_GLASS = register("quartz_glass", TransparentBlock::new, glass());
    public static final DeferredBlock<ConvexLensBlock> CONVEX_LENS = register("convex_lens", ConvexLensBlock::new, glass());
    public static final DeferredBlock<OpticalFiberBlock> QUARTZ_GLASS_OPTICAL_FIBER = registerFiber("quartz_glass_optical_fiber", 500);
    public static final DeferredBlock<OpticalFiberBlock> ERBIUM_OPTICAL_FIBER = registerFiber("erbium_optical_fiber", 5000);
    public static final DeferredBlock<LightMeterBlock> LIGHT_METER = register("light_meter", LightMeterBlock::new, metal());
    public static final DeferredBlock<CreativeLightSourceBlock> CREATIVE_LIGHT_SOURCE = register("creative_light_source", CreativeLightSourceBlock::new, metal());
    public static final DeferredBlock<BasicMachineCasingBlock> BASIC_MACHINE_CASING_BLOCK = register("basic_machine_casing", BasicMachineCasingBlock::new, metal());
    public static final DeferredBlock<LightDecomposerBlock> LIGHT_DECOMPOSER = register("light_decomposer", LightDecomposerBlock::new,
            metal().lightLevel(state -> state.getValue(LightDecomposerBlock.LIT) ? 13 : 0));

    static {
        addAlias("glass_optical_fiber", QUARTZ_GLASS_OPTICAL_FIBER);
        addAlias("convex_lanthanum_lens", CONVEX_LENS);
    }

    private static void addAlias(String oldName, DeferredBlock<?> block){
        ResourceLocation oldId = ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, oldName);
        BLOCKS.addAlias(oldId, block.getId());
        LanthanistItems.ITEMS.addAlias(oldId, block.getId());
    }

    static <T extends Block> DeferredBlock<T> register(String name, Function<Properties, T> factory, Properties properties){
        DeferredBlock<T> block = BLOCKS.registerBlock(name, factory, properties);
        LanthanistItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static DeferredBlock<OpticalFiberBlock> registerFiber(String name, int maxTransfer){
        return register(name, properties -> new OpticalFiberBlock(maxTransfer, properties),
                Properties.of().strength(0.5F).sound(SoundType.GLASS).noOcclusion());
    }

    private static Properties glass(){
        return Properties.of().strength(0.3F).sound(SoundType.GLASS).noOcclusion().isValidSpawn(Blocks::never)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false);
    }

    static Properties metal(){
        return mineral(MapColor.METAL, SoundType.METAL, 5.0F);
    }

    static Properties mineral(MapColor color, SoundType sound, float hardness){
        return Properties.of().mapColor(color).sound(sound).strength(hardness, 6.0F).requiresCorrectToolForDrops();
    }

    private LanthanistBlocks(){
    }
}
