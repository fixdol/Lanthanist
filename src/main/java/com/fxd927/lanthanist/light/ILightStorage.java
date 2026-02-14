package com.fxd927.lanthanist.light;

public interface ILightStorage {
    int receiveLight(int maxReceive, boolean simulate);

    int extractLight(int maxExtract, boolean simulate);

    int getLightStored();

    int getMaxLightStored();

    boolean canExtract();

    boolean canReceive();
}
