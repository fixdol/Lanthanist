package com.fxd927.lanthanist.light;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public interface ILightStorageProvider {
    @Nullable
    ILightStorage getLightStorage(@Nullable Direction side);
}
