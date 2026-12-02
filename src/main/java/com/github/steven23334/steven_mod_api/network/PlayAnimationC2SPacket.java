package com.github.steven23334.steven_mod_api.network;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * 客户端 -> 服务端：请求播放某个动画提供者的动画。
 */
public record PlayAnimationC2SPacket(int entityId, String providerId, String animationId,
                                     boolean loop) implements CustomPacketPayload {
    public static final Type<PlayAnimationC2SPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(StevenModAPI.MOD_ID, "play_animation"));

    public static final StreamCodec<FriendlyByteBuf, PlayAnimationC2SPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, PlayAnimationC2SPacket::entityId,
                    ByteBufCodecs.STRING_UTF8, PlayAnimationC2SPacket::providerId,
                    ByteBufCodecs.STRING_UTF8, PlayAnimationC2SPacket::animationId,
                    ByteBufCodecs.BOOL, PlayAnimationC2SPacket::loop,
                    PlayAnimationC2SPacket::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
