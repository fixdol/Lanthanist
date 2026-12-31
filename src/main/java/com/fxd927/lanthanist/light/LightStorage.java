package com.fxd927.lanthanist.light;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.Set;
import java.util.function.Predicate;

public class LightStorage implements ILightStorage, INBTSerializable<CompoundTag> {
    protected final int capacity;
    protected final int maxReceive;
    protected final int maxExtract;
    private final Predicate<Wavelength> filter;
    private Wavelength wavelength = Wavelength.WHITE;
    private int amount;

    public LightStorage(int capacity, int maxReceive, int maxExtract) {
        this(capacity, maxReceive, maxExtract, wavelength -> true);
    }

    public LightStorage(int capacity, int maxReceive, int maxExtract, Predicate<Wavelength> filter) {
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
        this.filter = filter;
    }

    protected void onChanged() {
    }

    protected int getDisposableAmount() {
        return 0;
    }

    @Override
    public int receiveLight(Wavelength received, int toReceive, boolean simulate) {
        if (!canReceive(received)) return 0;
        return insert(received, Math.min(maxReceive, toReceive), simulate);
    }

    @Override
    public int extractLight(Wavelength requested, int toExtract, boolean simulate) {
        if (!canExtract()) return 0;
        int extracted = Math.min(getLightStored(requested), Math.min(maxExtract, toExtract));
        if (extracted <= 0) return 0;
        if (!simulate) remove(extracted);
        return extracted;
    }

    public int generateLight(Wavelength generated, int toGenerate) {
        return insert(generated, toGenerate, false);
    }

    public void clear() {
        if (amount > 0) remove(amount);
    }

    public boolean consumeLight(LightRequirement requirement, int multiplier) {
        int cost = requirement.costOf(wavelength);
        if (cost == LightRequirement.UNUSABLE || (long) cost * multiplier > amount) return false;
        remove(cost * multiplier);
        return true;
    }

    protected final int getLeftoverOf(LightRequirement requirement, int multiplier) {
        int cost = requirement.costOf(wavelength);
        return cost == LightRequirement.UNUSABLE ? capacity : cost * multiplier - 1;
    }

    private boolean accepts(Wavelength other) {
        return wavelength.equals(other) || amount <= getDisposableAmount();
    }

    private int insert(Wavelength inserted, int toInsert, boolean simulate) {
        if (!accepts(inserted)) return 0;
        int kept = wavelength.equals(inserted) ? amount : 0;
        int accepted = Math.min(capacity - kept, toInsert);
        if (accepted <= 0) return 0;
        if (!simulate) {
            wavelength = inserted;
            amount = kept + accepted;
            onChanged();
        }
        return accepted;
    }

    private void remove(int removed) {
        amount -= removed;
        onChanged();
    }

    public Wavelength getWavelength() {
        return wavelength;
    }

    @Override
    public int getLightStored(Wavelength requested) {
        return wavelength.equals(requested) ? amount : 0;
    }

    @Override
    public int getLightStored() {
        return amount;
    }

    @Override
    public int getMaxLightStored() {
        return capacity;
    }

    @Override
    public Set<Wavelength> getStoredWavelengths() {
        return amount > 0 ? Set.of(wavelength) : Set.of();
    }

    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }

    @Override
    public boolean canReceive(Wavelength received) {
        return maxReceive > 0 && filter.test(received) && accepts(received);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (amount > 0) tag.putInt(wavelength.id(), amount);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        amount = 0;
        for (String id : tag.getAllKeys()) {
            Wavelength.byId(id).ifPresent(loaded -> {
                int loadedAmount = Math.min(tag.getInt(id), capacity);
                if (loadedAmount > amount) {
                    wavelength = loaded;
                    amount = loadedAmount;
                }
            });
        }
    }
}
