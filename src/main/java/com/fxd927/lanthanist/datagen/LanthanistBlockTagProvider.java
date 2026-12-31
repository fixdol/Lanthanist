package com.fxd927.lanthanist.datagen;

import net.minecraft.core.Holder;
import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.registries.LanthanistBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class LanthanistBlockTagProvider extends BlockTagsProvider {
    public LanthanistBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Lanthanist.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        LanthanistBlocks.BLOCKS.getEntries().stream().map(Holder::value).forEach(block -> {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block);
            if (block.defaultBlockState().requiresCorrectToolForDrops()) tag(BlockTags.NEEDS_IRON_TOOL).add(block);
        });
    }
}
