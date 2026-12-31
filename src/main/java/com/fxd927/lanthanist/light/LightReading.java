package com.fxd927.lanthanist.light;

import com.fxd927.lanthanist.block.LightMeterBlock;
import com.fxd927.lanthanist.block.blockentity.OpticalFiberBlockEntity;
import com.fxd927.lanthanist.capabilities.LanthanistCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record LightReading(Component name, List<Component> details, List<Entry> entries) {
    public record Entry(Wavelength wavelength, Component amount) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                Wavelength.STREAM_CODEC, Entry::wavelength,
                ComponentSerialization.STREAM_CODEC, Entry::amount,
                Entry::new
        );
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, LightReading> STREAM_CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, LightReading::name,
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), LightReading::details,
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), LightReading::entries,
            LightReading::new
    );

    public static List<LightReading> around(ServerLevel level, BlockPos pos) {
        List<LightReading> readings = new ArrayList<>();
        Set<LightNetwork> measured = new HashSet<>();
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            Component name = level.getBlockState(neighborPos).getBlock().getName();
            if (level.getBlockEntity(neighborPos) instanceof OpticalFiberBlockEntity fiber) {
                LightNetwork network = fiber.getOrBuildNetwork(level);
                if (measured.add(network)) readings.add(ofNetwork(name, network, level.getGameTime()));
                continue;
            }
            ILightStorage storage = level.getCapability(LanthanistCapabilities.LightStorage.BLOCK, neighborPos, direction.getOpposite());
            if (storage != null && storage != LightMeterBlock.PROBE) readings.add(ofStorage(name, storage));
        }
        return readings;
    }

    private static LightReading ofNetwork(Component name, LightNetwork network, long gameTime) {
        Map<Wavelength, Float> flow = network.getFlow().perTick(gameTime);
        float total = 0.0F;
        List<Entry> entries = new ArrayList<>();
        for (Map.Entry<Wavelength, Float> entry : flow.entrySet()) {
            float amount = entry.getValue();
            total += amount;
            entries.add(new Entry(entry.getKey(), amount > 0 ? text("flow", format(amount)) : text("waiting")));
        }
        return new LightReading(name, List.of(
                text("network", network.getFiberCount(), network.getEndpointCount()),
                text("total_flow", format(total)),
                text("limit", network.getMaxTransfer())
        ), entries);
    }

    private static LightReading ofStorage(Component name, ILightStorage storage) {
        List<Entry> entries = new ArrayList<>();
        for (Wavelength wavelength : storage.getStoredWavelengths()) {
            entries.add(new Entry(wavelength, text("stored", storage.getLightStored(wavelength))));
        }
        return new LightReading(name, List.of(text("total_stored", storage.getLightStored(), storage.getMaxLightStored())), entries);
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("gui.lanthanist.light_meter." + key, args);
    }

    private static String format(float amount) {
        return String.format(Locale.ROOT, "%.1f", amount);
    }
}
