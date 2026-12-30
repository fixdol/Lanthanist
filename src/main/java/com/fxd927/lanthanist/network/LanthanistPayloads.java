package com.fxd927.lanthanist.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class LanthanistPayloads {
    private LanthanistPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(LightMeterPayload.TYPE, LightMeterPayload.STREAM_CODEC, LightMeterPayload::handle);
        registrar.playToServer(CreativeLightSourcePayload.TYPE, CreativeLightSourcePayload.STREAM_CODEC, CreativeLightSourcePayload::handle);
    }
}
