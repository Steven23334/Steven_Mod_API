package com.github.steven23334.steven_mod_api.network;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * 客户端 -> 服务端：请求停止某个动画提供者的动画。
 */
public record StopAnimationC2SPacket(int entityId, String providerId) implements CustomPacketPayload {
    public static final Type<StopAnimationC2SPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(StevenModAPI.MOD_ID, "stop_animation"));

    public static final StreamCodec<FriendlyByteBuf, StopAnimationC2SPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, StopAnimationC2SPacket::entityId,
                    ByteBufCodecs.STRING_UTF8, StopAnimationC2SPacket::providerId,
                    StopAnimationC2SPacket::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
