package com.fxd927.lanthanist.registries;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Locale;

public enum LanthanistMetals {
    NEODYMIUM,
    DYSPROSIUM,
    ERBIUM,
    LANTHANUM,
    CERIUM,
    SAMARIUM,
    YTTRIUM;

    private final String id = name().toLowerCase(Locale.ROOT);
    private final DeferredItem<Item> ingot = LanthanistItems.ITEMS.registerSimpleItem(id + "_ingot");
    private final DeferredItem<Item> nugget = LanthanistItems.ITEMS.registerSimpleItem(id + "_nugget");
    private final DeferredItem<Item> dust = LanthanistItems.ITEMS.registerSimpleItem(id + "_dust");
    private final DeferredBlock<Block> block = LanthanistBlocks.register(id + "_block", Block::new, LanthanistBlocks.metal());

    public String id() {
        return id;
    }

    public DeferredItem<Item> ingot() {
        return ingot;
    }

    public DeferredItem<Item> nugget() {
        return nugget;
    }

    public DeferredItem<Item> dust() {
        return dust;
    }

    public DeferredBlock<Block> block() {
        return block;
    }

    public static void init() {
    }
}
