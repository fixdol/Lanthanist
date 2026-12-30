package com.fxd927.lanthanist.registries;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.menu.CreativeLightSourceMenu;
import com.fxd927.lanthanist.menu.LightDecomposerMenu;
import com.fxd927.lanthanist.menu.LightMeterMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class LanthanistMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, Lanthanist.MODID);

    public static final Supplier<MenuType<LightDecomposerMenu>> LIGHT_DECOMPOSER = MENU_TYPES.register("light_decomposer",
            () -> IMenuTypeExtension.create(LightDecomposerMenu::new));

    public static final Supplier<MenuType<LightMeterMenu>> LIGHT_METER = MENU_TYPES.register("light_meter",
            () -> IMenuTypeExtension.create((containerId, inventory, buffer) -> new LightMeterMenu(containerId, inventory)));

    public static final Supplier<MenuType<CreativeLightSourceMenu>> CREATIVE_LIGHT_SOURCE = MENU_TYPES.register("creative_light_source",
            () -> IMenuTypeExtension.create(CreativeLightSourceMenu::new));

    private LanthanistMenuTypes(){
    }
}
