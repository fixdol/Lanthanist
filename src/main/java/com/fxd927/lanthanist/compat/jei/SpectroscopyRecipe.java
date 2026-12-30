package com.fxd927.lanthanist.compat.jei;

import com.fxd927.lanthanist.light.LightRequirement;
import com.fxd927.lanthanist.light.Wavelength;

import java.util.List;

public record SpectroscopyRecipe(LightRequirement input, List<Wavelength> outputs) {
}
