package com.github.steven23334.steven_mod_api.network;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.steven23334.steven_mod_api.animation.AnimationServer;
import com.github.steven23334.steven_mod_api.compat.tlm.ApiContainer;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmPresence;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = StevenModAPI.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetwork {
    private ModNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                OpenApiContainerC2SPacket.TYPE,
                OpenApiContainerC2SPacket.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (!TlmPresence.isLoaded()) {
                        return;
                    }
                    var player = context.player();
                    // 关键：第二个参数把 entityId 写进发往客户端的 buffer
                    player.openMenu(ApiContainer.create(payload.entityId()),
                            buf -> buf.writeInt(payload.entityId()));
                }));
        registrar.playToServer(
                PlayAnimationC2SPacket.TYPE,
                PlayAnimationC2SPacket.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        AnimationServer.play(player, payload.entityId(), payload.providerId(),
                                payload.animationId(), payload.loop());
                    }
                }));
        registrar.playToServer(
                StopAnimationC2SPacket.TYPE,
                StopAnimationC2SPacket.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        AnimationServer.stop(player, payload.entityId(), payload.providerId());
                    }
                }));
        registrar.playToClient(
                AnimationSyncS2CPacket.TYPE,
                AnimationSyncS2CPacket.STREAM_CODEC,
                AnimationSyncS2CPacket::handle);
    }
}
