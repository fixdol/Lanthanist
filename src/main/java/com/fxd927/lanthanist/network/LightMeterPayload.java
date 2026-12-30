package com.fxd927.lanthanist.network;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.light.LightReading;
import com.fxd927.lanthanist.menu.LightMeterMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record LightMeterPayload(int containerId, List<LightReading> readings) implements CustomPacketPayload {
    public static final Type<LightMeterPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "light_meter"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LightMeterPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LightMeterPayload::containerId,
            LightReading.STREAM_CODEC.apply(ByteBufCodecs.list()), LightMeterPayload::readings,
            LightMeterPayload::new
    );

    public void handle(IPayloadContext context) {
        if (context.player().containerMenu instanceof LightMeterMenu menu && menu.containerId == containerId) {
            menu.setReadings(readings);
        }
    }

    @Override
    public Type<LightMeterPayload> type() {
        return TYPE;
    }
}
