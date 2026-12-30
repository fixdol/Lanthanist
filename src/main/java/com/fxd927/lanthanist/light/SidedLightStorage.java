package com.fxd927.lanthanist.light;

import java.util.Set;

public record SidedLightStorage(ILightStorage delegate, boolean allowReceive, boolean allowExtract) implements ILightStorage {
    public static SidedLightStorage input(ILightStorage delegate) {
        return new SidedLightStorage(delegate, true, false);
    }

    public static SidedLightStorage output(ILightStorage delegate) {
        return new SidedLightStorage(delegate, false, true);
    }

    @Override
    public int receiveLight(Wavelength wavelength, int maxReceive, boolean simulate) {
        return allowReceive ? delegate.receiveLight(wavelength, maxReceive, simulate) : 0;
    }

    @Override
    public int extractLight(Wavelength wavelength, int maxExtract, boolean simulate) {
        return allowExtract ? delegate.extractLight(wavelength, maxExtract, simulate) : 0;
    }

    @Override
    public int getLightStored(Wavelength wavelength) {
        return delegate.getLightStored(wavelength);
    }

    @Override
    public int getLightStored() {
        return delegate.getLightStored();
    }

    @Override
    public int getMaxLightStored() {
        return delegate.getMaxLightStored();
    }

    @Override
    public Set<Wavelength> getStoredWavelengths() {
        return delegate.getStoredWavelengths();
    }

    @Override
    public boolean canExtract() {
        return allowExtract && delegate.canExtract();
    }

    @Override
    public boolean canReceive(Wavelength wavelength) {
        return allowReceive && delegate.canReceive(wavelength);
    }
}
