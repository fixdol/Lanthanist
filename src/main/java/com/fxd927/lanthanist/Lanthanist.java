package com.fxd927.lanthanist;

import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.light.ILightStorage;
import com.fxd927.lanthanist.light.ILightStorageProvider;
import com.fxd927.lanthanist.registries.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import javax.annotation.Nullable;

import static com.mojang.text2speech.Narrator.LOGGER;

@Mod(Lanthanist.MODID)
public class Lanthanist
{
    public static final String MODID = "lanthanist";

    public Lanthanist(IEventBus modEventBus, ModContainer modContainer)
    {
        modEventBus.addListener(this::commonSetup);
        LanthanistCreativeModeTabs.CREATIVE_MODE_TAB.register(modEventBus);
        LanthanistBlocks.BLOCKS.register(modEventBus);
        LanthanistBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
        LanthanistItems.ITEMS.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS){
            event.accept(LanthanistItems.DYSPROSIUM_INGOT);
            event.accept(LanthanistItems.DYSPROSIUM_NUGGET);
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS){
            event.accept(LanthanistBlocks.DYSPROSIUM_BLOCK);
        }
    }

    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        registerEnergyCapability(event, LanthanistBlocks.SUN_ABSORBER.get());
        registerEnergyCapability(event, LanthanistBlocks.GLASS_OPTICAL_FIBER_BLOCK.get());
        registerEnergyCapability(event, LanthanistBlocks.LIGHT_ACCUMULATOR_BLOCK.get());
    }

    private static void registerEnergyCapability(RegisterCapabilitiesEvent event, Block block) {
        event.registerBlock(
                LanthanistCapabilities.LightStorage.BLOCK,
                Lanthanist::provideLightCapability,
                block
        );
        LOGGER.info("Registered energy capability for block {}", block);
    }

    private static @Nullable ILightStorage provideLightCapability(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable BlockEntity blockEntity,
            Direction direction
    ) {
        if (blockEntity instanceof ILightStorageProvider lightStorageProvider) {
            return lightStorageProvider.getLightStorage();
        }
        return null;
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
        }
    }
}
