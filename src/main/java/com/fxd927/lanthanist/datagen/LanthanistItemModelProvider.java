package com.fxd927.lanthanist.datagen;

import net.minecraft.core.Holder;
import net.minecraft.world.item.BlockItem;
import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.registries.LanthanistItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class LanthanistItemModelProvider extends ItemModelProvider {
    public LanthanistItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Lanthanist.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        LanthanistItems.ITEMS.getEntries().stream().map(Holder::value)
                .filter(item -> !(item instanceof BlockItem))
                .forEach(this::basicItem);
    }
}
