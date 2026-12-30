package com.fxd927.lanthanist.registries;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.LanthanistFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class LanthanistCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Lanthanist.MODID);

    public static final Supplier<CreativeModeTab> LANTHANIST = CREATIVE_MODE_TAB.register("lanthanist",
            () -> CreativeModeTab.builder()
                    .icon(() -> LanthanistMetals.DYSPROSIUM.ingot().toStack())
                    .title(Component.translatable("creativetab.lanthanist.lanthanist"))
                    .displayItems((parameters, output) -> {
                        addItems(output, true);
                        addItems(output, false);
                    })
                    .build());

    private static void addItems(CreativeModeTab.Output output, boolean blocks){
        LanthanistItems.ITEMS.getEntries().stream()
                .filter(item -> item.get() instanceof BlockItem == blocks && LanthanistFeatures.isVisible(item.get()))
                .forEach(item -> output.accept(item.get()));
    }

    private LanthanistCreativeModeTabs(){
    }
}
