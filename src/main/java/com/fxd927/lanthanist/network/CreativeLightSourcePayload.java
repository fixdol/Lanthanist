package com.fxd927.lanthanist.network;

import com.fxd927.lanthanist.Lanthanist;
import com.fxd927.lanthanist.light.Wavelength;
import com.fxd927.lanthanist.menu.CreativeLightSourceMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CreativeLightSourcePayload(int containerId, Wavelength wavelength, int output) implements CustomPacketPayload {
    public static final Type<CreativeLightSourcePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Lanthanist.MODID, "creative_light_source"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CreativeLightSourcePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CreativeLightSourcePayload::containerId,
            Wavelength.STREAM_CODEC, CreativeLightSourcePayload::wavelength,
            ByteBufCodecs.VAR_INT, CreativeLightSourcePayload::output,
            CreativeLightSourcePayload::new
    );

    public void handle(IPayloadContext context) {
        Player player = context.player();
        if (player.containerMenu instanceof CreativeLightSourceMenu menu && menu.containerId == containerId && menu.stillValid(player)) {
            menu.configure(wavelength, output);
        }
    }

    @Override
    public Type<CreativeLightSourcePayload> type() {
        return TYPE;
    }
}
