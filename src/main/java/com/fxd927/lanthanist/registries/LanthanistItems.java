package com.fxd927.lanthanist.registries;

import com.fxd927.lanthanist.Lanthanist;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class LanthanistItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Lanthanist.MODID);

    public static final DeferredItem<Item> RAW_RARE_EARTH = ITEMS.registerSimpleItem("raw_rare-earth");
    public static final DeferredItem<Item> CRUSHED_RARE_EARTH = ITEMS.registerSimpleItem("crushed_rare-earth");
    public static final DeferredItem<Item> PRISM = ITEMS.registerSimpleItem("prism");
    public static final DeferredItem<Item> PHOTOTHERMAL_ELEMENT = ITEMS.registerSimpleItem("photothermal_element");
    public static final DeferredItem<Item> LIGHT_PRESSURE_ELEMENT = ITEMS.registerSimpleItem("light_pressure_element");
    public static final DeferredItem<Item> LIGHT_INPUT_PANEL = ITEMS.registerSimpleItem("light_input_panel");
    public static final DeferredItem<Item> LIGHT_OUTPUT_PANEL = ITEMS.registerSimpleItem("light_output_panel");
    public static final DeferredItem<Item> ITEM_INPUT_PANEL = ITEMS.registerSimpleItem("item_input_panel");
    public static final DeferredItem<Item> ITEM_OUTPUT_PANEL = ITEMS.registerSimpleItem("item_output_panel");
    public static final DeferredItem<Item> HEATING_PANEL = ITEMS.registerSimpleItem("heating_panel");
    public static final DeferredItem<Item> SPECTROSCOPY_PANEL = ITEMS.registerSimpleItem("spectroscopy_panel");
    public static final DeferredItem<Item> ROTATION_PANEL = ITEMS.registerSimpleItem("rotation_panel");

    static {
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "input_panel"), LIGHT_INPUT_PANEL.getId());
        ITEMS.addAlias(ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "output_panel"), LIGHT_OUTPUT_PANEL.getId());
    }

    private LanthanistItems(){
    }
}
