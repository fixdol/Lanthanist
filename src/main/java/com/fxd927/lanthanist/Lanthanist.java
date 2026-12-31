package com.fxd927.lanthanist;

import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import com.fxd927.lanthanist.client.PanelOverlay;
import com.fxd927.lanthanist.client.model.ConvexLensModel;
import com.fxd927.lanthanist.client.renderer.BasicMachineCasingRenderer;
import com.fxd927.lanthanist.client.screen.CreativeLightSourceScreen;
import com.fxd927.lanthanist.client.screen.LightDecomposerScreen;
import com.fxd927.lanthanist.client.screen.LightMeterScreen;
import com.fxd927.lanthanist.network.LanthanistPayloads;
import com.fxd927.lanthanist.registries.*;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(Lanthanist.MODID)
public class Lanthanist
{
    public static final String MODID = "lanthanist";

    public Lanthanist(IEventBus modEventBus, ModContainer modContainer)
    {
        modEventBus.addListener(this::commonSetup);
        LanthanistCreativeModeTabs.CREATIVE_MODE_TAB.register(modEventBus);
        LanthanistMetals.init();
        LanthanistBlocks.BLOCKS.register(modEventBus);
        LanthanistBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
        LanthanistItems.ITEMS.register(modEventBus);
        LanthanistMenuTypes.MENU_TYPES.register(modEventBus);
        LanthanistRecipes.RECIPE_TYPES.register(modEventBus);
        LanthanistRecipes.RECIPE_SERIALIZERS.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(LanthanistCapabilities::register);
        modEventBus.addListener(LanthanistPayloads::register);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        for (LanthanistMetals metal : LanthanistMetals.values()) {
            if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                event.accept(metal.ingot());
                event.accept(metal.nugget());
                event.accept(metal.dust());
            } else if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
                event.accept(metal.block());
            }
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
        {
            event.registerBlockEntityRenderer(LanthanistBlockEntityTypes.BASIC_MACHINE_CASING.get(), BasicMachineCasingRenderer::new);
        }

        @SubscribeEvent
        public static void modifyModels(ModelEvent.ModifyBakingResult event)
        {
            ConvexLensModel.register(event.getModels(), LanthanistBlocks.CONVEX_LENS.get());
        }

        @SubscribeEvent
        public static void registerGuiLayers(RegisterGuiLayersEvent event)
        {
            event.registerAbove(VanillaGuiLayers.CROSSHAIR, ResourceLocation.fromNamespaceAndPath(MODID, "panel_overlay"), PanelOverlay::render);
        }

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event)
        {
            event.register(LanthanistMenuTypes.LIGHT_DECOMPOSER.get(), LightDecomposerScreen::new);
            event.register(LanthanistMenuTypes.LIGHT_METER.get(), LightMeterScreen::new);
            event.register(LanthanistMenuTypes.CREATIVE_LIGHT_SOURCE.get(), CreativeLightSourceScreen::new);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
        }
    }
}
