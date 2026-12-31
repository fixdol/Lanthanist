package com.fxd927.lanthanist.light;

import java.util.Set;

public interface ILightStorage {
    int receiveLight(Wavelength wavelength, int maxReceive, boolean simulate);

    int extractLight(Wavelength wavelength, int maxExtract, boolean simulate);

    int getLightStored(Wavelength wavelength);

    int getLightStored();

    int getMaxLightStored();

    Set<Wavelength> getStoredWavelengths();

    boolean canExtract();

    boolean canReceive(Wavelength wavelength);
}
