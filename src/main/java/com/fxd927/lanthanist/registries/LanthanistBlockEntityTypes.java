package com.fxd927.lanthanist.registries;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.block.blockentity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Arrays;
import java.util.function.Supplier;

public class LanthanistBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Lanthanist.MODID);

    public static final Supplier<BlockEntityType<SunAbsorberBlockEntity>> SUN_ABSORBER = register("sun_absorber", SunAbsorberBlockEntity::new, LanthanistBlocks.SUN_ABSORBER);
    public static final Supplier<BlockEntityType<LightAccumulatorBlockEntity>> LIGHT_ACCUMULATOR = register("light_accumulator", LightAccumulatorBlockEntity::new, LanthanistBlocks.LIGHT_ACCUMULATOR_BLOCK);
    public static final Supplier<BlockEntityType<OpticalFiberBlockEntity>> OPTICAL_FIBER = register("optical_fiber", OpticalFiberBlockEntity::new,
            LanthanistBlocks.QUARTZ_GLASS_OPTICAL_FIBER, LanthanistBlocks.ERBIUM_OPTICAL_FIBER);
    public static final Supplier<BlockEntityType<CreativeLightSourceBlockEntity>> CREATIVE_LIGHT_SOURCE = register("creative_light_source", CreativeLightSourceBlockEntity::new, LanthanistBlocks.CREATIVE_LIGHT_SOURCE);
    public static final Supplier<BlockEntityType<BasicMachineCasingBlockEntity>> BASIC_MACHINE_CASING = register("basic_machine_casing", BasicMachineCasingBlockEntity::new, LanthanistBlocks.BASIC_MACHINE_CASING_BLOCK);
    public static final Supplier<BlockEntityType<LightDecomposerBlockEntity>> LIGHT_DECOMPOSER = register("light_decomposer", LightDecomposerBlockEntity::new, LanthanistBlocks.LIGHT_DECOMPOSER);

    static {
        BLOCK_ENTITY_TYPES.addAlias(ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "glass_optical_fiber"),
                ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "optical_fiber"));
    }

    @SafeVarargs
    private static <T extends BlockEntity> Supplier<BlockEntityType<T>> register(String name, BlockEntityType.BlockEntitySupplier<T> factory, Supplier<? extends Block>... blocks){
        return BLOCK_ENTITY_TYPES.register(name, () -> BlockEntityType.Builder.of(factory, Arrays.stream(blocks).map(Supplier::get).toArray(Block[]::new)).build(null));
    }

    private LanthanistBlockEntityTypes(){
    }
}
