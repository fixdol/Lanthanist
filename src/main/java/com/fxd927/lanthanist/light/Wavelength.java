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

public record Wavelength(int min, int max) implements Comparable<Wavelength> {
    public static final int MIN_NANOMETERS = 10;
    public static final int MAX_NANOMETERS = 1_000_000;

    private static final int WHITE_MARKER = 0;
    private static final String WHITE_ID = "white";
    private static final String OLD_WHITE_ID = "sunlight";
    private static final String RANGE_SEPARATOR = "-";

    public static final Wavelength WHITE = new Wavelength(WHITE_MARKER, WHITE_MARKER);
    public static final Wavelength RED = range(591, 659);
    public static final Wavelength GREEN = range(524, 591);
    public static final Wavelength BLUE = range(456, 524);

    public static final int WHITE_COST = 4;
    public static final int RANGE_COST = 2;

    public static final Codec<Wavelength> CODEC = Codec.STRING.comapFlatMap(
            id -> byId(id).map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Invalid wavelength: " + id)),
            Wavelength::id
    );
    public static final StreamCodec<ByteBuf, Wavelength> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Wavelength::min,
            ByteBufCodecs.VAR_INT, Wavelength::max,
            Wavelength::new
    );

    public Wavelength {
        boolean white = min == WHITE_MARKER && max == WHITE_MARKER;
        if (!white && (min < MIN_NANOMETERS || max > MAX_NANOMETERS || min > max)) {
            throw new IllegalArgumentException("Wavelength out of range: " + min + "-" + max + " nm");
        }
    }

    public static Wavelength of(int nanometers) {
        return range(nanometers, nanometers);
    }

    public static Wavelength range(int min, int max) {
        if (min == WHITE_MARKER) {
            throw new IllegalArgumentException("Use Wavelength.WHITE for white light");
        }
        return new Wavelength(min, max);
    }

    public int nanometers() {
        return (min + max) / 2;
    }

    public boolean isWhite() {
        return min == WHITE_MARKER;
    }

    public boolean isRange() {
        return min != max;
    }

    public boolean includes(Wavelength other) {
        return !isWhite() && !other.isWhite() && min <= other.min && max >= other.max;
    }

    public String id() {
        if (isWhite()) return WHITE_ID;
        return isRange() ? min + RANGE_SEPARATOR + max : Integer.toString(min);
    }

    public static Optional<Wavelength> byId(String id) {
        if (WHITE_ID.equals(id) || OLD_WHITE_ID.equals(id)) return Optional.of(WHITE);
        try {
            String[] ends = id.split(RANGE_SEPARATOR, 2);
            return Optional.of(range(Integer.parseInt(ends[0]), Integer.parseInt(ends[ends.length - 1])));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public Component getDisplayName() {
        if (isWhite()) return Component.translatable("light.lanthanist.white");
        return isRange()
                ? Component.translatable("light.lanthanist.range", min, max)
                : Component.translatable("light.lanthanist.monochromatic", min);
    }

    public Component getBandName() {
        return Component.translatable("light.lanthanist.band." + band());
    }

    private int hue() {
        if (equals(RED)) return 680;
        if (equals(GREEN)) return 530;
        return equals(BLUE) ? 460 : nanometers();
    }

    private String band() {
        if (isWhite()) return "all";
        int nanometers = hue();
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
        int nanometers = hue();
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
        int byMin = Integer.compare(min, other.min);
        return byMin != 0 ? byMin : Integer.compare(max, other.max);
    }
}
