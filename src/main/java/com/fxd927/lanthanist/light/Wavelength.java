package com.fxd927.lanthanist.light;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

import java.util.Optional;

public record Wavelength(int nanometers) implements Comparable<Wavelength> {
    public static final int MIN_NANOMETERS = 10;
    public static final int MAX_NANOMETERS = 1_000_000;

    private static final int WHITE_MARKER = 0;
    private static final String WHITE_ID = "white";
    private static final String OLD_WHITE_ID = "sunlight";

    public static final Wavelength WHITE = new Wavelength(WHITE_MARKER);

    public static final int WHITE_COST = 4;

    public static final Codec<Wavelength> CODEC = Codec.STRING.comapFlatMap(
            id -> byId(id).map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Invalid wavelength: " + id)),
            Wavelength::id
    );
    public static final StreamCodec<ByteBuf, Wavelength> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Wavelength::new, Wavelength::nanometers);

    public Wavelength {
        if (nanometers != WHITE_MARKER && (nanometers < MIN_NANOMETERS || nanometers > MAX_NANOMETERS)) {
            throw new IllegalArgumentException("Wavelength out of range: " + nanometers + " nm");
        }
    }

    public static Wavelength of(int nanometers) {
        if (nanometers == WHITE_MARKER) {
            throw new IllegalArgumentException("Use Wavelength.WHITE for white light");
        }
        return new Wavelength(nanometers);
    }

    public boolean isWhite() {
        return nanometers == WHITE_MARKER;
    }

    public String id() {
        return isWhite() ? WHITE_ID : Integer.toString(nanometers);
    }

    public static Optional<Wavelength> byId(String id) {
        if (WHITE_ID.equals(id) || OLD_WHITE_ID.equals(id)) return Optional.of(WHITE);
        try {
            return Optional.of(of(Integer.parseInt(id)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public Component getDisplayName() {
        return isWhite()
                ? Component.translatable("light.lanthanist.white")
                : Component.translatable("light.lanthanist.monochromatic", nanometers);
    }

    public Component getBandName() {
        return Component.translatable("light.lanthanist.band." + band());
    }

    private String band() {
        if (isWhite()) return "all";
        if (nanometers < 380) return "ultraviolet";
        if (nanometers < 450) return "violet";
        if (nanometers < 495) return "blue";
        if (nanometers < 570) return "green";
        if (nanometers < 590) return "yellow";
        if (nanometers < 620) return "orange";
        return nanometers <= 780 ? "red" : "infrared";
    }

    public int color() {
        if (isWhite()) return 0xFFFFFF;
        float red = 0.0F;
        float green = 0.0F;
        float blue = 0.0F;
        if (nanometers < 440) {
            red = Mth.clamp((440 - nanometers) / 60.0F, 0.0F, 0.75F);
            blue = 1.0F;
        } else if (nanometers < 490) {
            green = (nanometers - 440) / 50.0F;
            blue = 1.0F;
        } else if (nanometers < 510) {
            green = 1.0F;
            blue = (510 - nanometers) / 20.0F;
        } else if (nanometers < 580) {
            red = (nanometers - 510) / 70.0F;
            green = 1.0F;
        } else if (nanometers < 645) {
            red = 1.0F;
            green = (645 - nanometers) / 65.0F;
        } else {
            red = nanometers <= 780 ? 1.0F : 0.6F;
        }
        return FastColor.ARGB32.color(0, Math.round(red * 255), Math.round(green * 255), Math.round(blue * 255));
    }

    @Override
    public int compareTo(Wavelength other) {
        return Integer.compare(nanometers, other.nanometers);
    }
}
