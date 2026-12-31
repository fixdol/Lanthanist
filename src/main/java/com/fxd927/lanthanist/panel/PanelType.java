package com.fxd927.lanthanist.panel;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.registries.LanthanistItems;
import com.fxd927.lanthanist.registries.LanthanistMetals;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public enum PanelType {
    LIGHT_INPUT(() -> LanthanistItems.LIGHT_INPUT_PANEL.get(), "light_input_panel"),
    LIGHT_OUTPUT(() -> LanthanistItems.LIGHT_OUTPUT_PANEL.get(), "light_output_panel"),
    ITEM_INPUT(() -> LanthanistItems.ITEM_INPUT_PANEL.get(), "item_input_panel"),
    ITEM_OUTPUT(() -> LanthanistItems.ITEM_OUTPUT_PANEL.get(), "item_output_panel"),
    HEATING(() -> LanthanistItems.HEATING_PANEL.get(), "heating_panel", "heating_panel_on"),
    SPECTROSCOPY(() -> LanthanistItems.SPECTROSCOPY_PANEL.get(), "spectroscopy_panel", "spectroscopy_panel_on"),
    ROTATION(() -> LanthanistItems.ROTATION_PANEL.get(), "rotation_panel", "rotation_panel_on"),
    COMPRESSION(() -> LanthanistItems.COMPRESSION_PANEL.get(), "compression_panel", "compression_panel_on"),
    NEODYMIUM(() -> LanthanistMetals.NEODYMIUM.ingot().get(), "neodymium_block"),
    DYSPROSIUM(() -> LanthanistMetals.DYSPROSIUM.ingot().get(), "dysprosium_block"),
    LANTHANUM(() -> LanthanistMetals.LANTHANUM.ingot().get(), "lanthanum_block");

    private final Supplier<Item> item;
    private final ResourceLocation texture;
    private final ResourceLocation activeTexture;
    private final boolean property;

    PanelType(Supplier<Item> item, String texture) {
        this(item, texture, texture, false);
    }

    PanelType(Supplier<Item> item, String texture, String activeTexture) {
        this(item, texture, activeTexture, true);
    }

    PanelType(Supplier<Item> item, String texture, String activeTexture, boolean property) {
        this.item = item;
        this.texture = blockTexture(texture);
        this.activeTexture = blockTexture(activeTexture);
        this.property = property;
    }

    private static ResourceLocation blockTexture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "block/" + name);
    }

    public ResourceLocation getTexture(boolean active) {
        return active ? activeTexture : texture;
    }

    public boolean isProperty() {
        return property;
    }

    @Nullable
    public static PanelType of(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (PanelType type : values()) {
            if (stack.getItem() == type.item.get()) return type;
        }
        return null;
    }
}
