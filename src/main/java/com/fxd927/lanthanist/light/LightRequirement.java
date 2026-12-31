package com.fxd927.lanthanist.light;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

import java.util.Optional;

public record LightRequirement(Optional<Wavelength> wavelength, boolean exact, int lightPerTick) {
    public static final int UNUSABLE = -1;

    public static final MapCodec<LightRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Wavelength.CODEC.optionalFieldOf("wavelength").forGetter(LightRequirement::wavelength),
            Codec.BOOL.optionalFieldOf("exact_wavelength", false).forGetter(LightRequirement::exact),
            ExtraCodecs.POSITIVE_INT.fieldOf("light_per_tick").forGetter(LightRequirement::lightPerTick)
    ).apply(instance, LightRequirement::new));

    public static final StreamCodec<ByteBuf, LightRequirement> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(Wavelength.STREAM_CODEC), LightRequirement::wavelength,
            ByteBufCodecs.BOOL, LightRequirement::exact,
            ByteBufCodecs.VAR_INT, LightRequirement::lightPerTick,
            LightRequirement::new
    );

    public static LightRequirement any(int lightPerTick) {
        return new LightRequirement(Optional.empty(), false, lightPerTick);
    }

    public static LightRequirement of(Wavelength wavelength, int lightPerTick) {
        return new LightRequirement(Optional.of(wavelength), false, lightPerTick);
    }

    public static LightRequirement exactly(Wavelength wavelength, int lightPerTick) {
        return new LightRequirement(Optional.of(wavelength), true, lightPerTick);
    }

    public int costOf(Wavelength supplied) {
        if (wavelength.isEmpty()) return lightPerTick;
        Wavelength required = wavelength.get();
        if (required.equals(supplied) || required.includes(supplied)) return lightPerTick;
        if (exact) return UNUSABLE;
        if (supplied.isWhite()) return lightPerTick * Wavelength.WHITE_COST;
        return supplied.includes(required) ? lightPerTick * Wavelength.RANGE_COST : UNUSABLE;
    }

    public boolean accepts(Wavelength supplied) {
        return costOf(supplied) != UNUSABLE;
    }

    public Component getDisplayName() {
        if (wavelength.isEmpty()) return Component.translatable("light.lanthanist.any");
        Component name = wavelength.get().getDisplayName();
        return exact ? Component.translatable("light.lanthanist.exact", name) : name;
    }
}
