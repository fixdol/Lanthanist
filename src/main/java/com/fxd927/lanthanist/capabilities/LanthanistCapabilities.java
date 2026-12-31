package com.fxd927.lanthanist.capabilities;

import com.fxd927.lanthanist.block.LightMeterBlock;
import com.fxd927.lanthanist.block.blockentity.BasicMachineCasingBlockEntity;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.registries.LanthanistBlockEntityTypes;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

public final class LanthanistCapabilities {
    private static ResourceLocation create(String path) {
        return ResourceLocation.fromNamespaceAndPath("lanthanist", path);
    }

    private LanthanistCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        registerLight(event, LanthanistBlockEntityTypes.SUN_ABSORBER.get());
        registerLight(event, LanthanistBlockEntityTypes.LIGHT_ACCUMULATOR.get());
        registerLight(event, LanthanistBlockEntityTypes.OPTICAL_FIBER.get());
        registerLight(event, LanthanistBlockEntityTypes.BASIC_MACHINE_CASING.get());
        registerLight(event, LanthanistBlockEntityTypes.CREATIVE_LIGHT_SOURCE.get());
        registerLight(event, LanthanistBlockEntityTypes.LIGHT_DECOMPOSER.get());

        event.registerBlock(LightStorage.BLOCK, (level, pos, state, blockEntity, side) -> LightMeterBlock.PROBE, LanthanistBlocks.LIGHT_METER.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LanthanistBlockEntityTypes.BASIC_MACHINE_CASING.get(), BasicMachineCasingBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LanthanistBlockEntityTypes.LIGHT_DECOMPOSER.get(),
                (blockEntity, side) -> side == null ? blockEntity.getItems() : blockEntity.getAutomation());
    }

    private static <T extends BlockEntity & ILightStorageProvider> void registerLight(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(LightStorage.BLOCK, type, (blockEntity, side) -> blockEntity.getLightStorage(side));
    }

    public static final class LightStorage {
        public static final BlockCapability<ILightStorage, @Nullable Direction> BLOCK = BlockCapability.createSided(LanthanistCapabilities.create("light"), ILightStorage.class);
        public static final EntityCapability<ILightStorage, @Nullable Direction> ENTITY = EntityCapability.createSided(LanthanistCapabilities.create("light"), ILightStorage.class);
        public static final ItemCapability<ILightStorage, @Nullable Void> ITEM = ItemCapability.createVoid(LanthanistCapabilities.create("light"), ILightStorage.class);

        private LightStorage() {
        }
    }
}
