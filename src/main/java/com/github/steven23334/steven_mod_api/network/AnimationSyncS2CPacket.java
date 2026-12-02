package com.github.steven23334.steven_mod_api.network;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.steven23334.steven_mod_api.client.animation.AnimationProvider;
import com.github.steven23334.steven_mod_api.client.animation.AnimationProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * 服务端 -> 客户端：把某个动画提供者的播放状态同步给正在追踪目标的客户端。
 */
public record AnimationSyncS2CPacket(int entityId, String providerId, String animationId,
                                     boolean loop, boolean playing) implements CustomPacketPayload {
    public static final Type<AnimationSyncS2CPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(StevenModAPI.MOD_ID, "animation_sync"));

    public static final StreamCodec<FriendlyByteBuf, AnimationSyncS2CPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, AnimationSyncS2CPacket::entityId,
                    ByteBufCodecs.STRING_UTF8, AnimationSyncS2CPacket::providerId,
                    ByteBufCodecs.STRING_UTF8, AnimationSyncS2CPacket::animationId,
                    ByteBufCodecs.BOOL, AnimationSyncS2CPacket::loop,
                    ByteBufCodecs.BOOL, AnimationSyncS2CPacket::playing,
                    AnimationSyncS2CPacket::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AnimationSyncS2CPacket message, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> handleOnClient(message));
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleOnClient(AnimationSyncS2CPacket message) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Entity entity = level.getEntity(message.entityId());
        if (entity == null) {
            return;
        }
        AnimationProvider provider = AnimationProviderRegistry.get(message.providerId());
        if (provider != null) {
            provider.onClientSync(entity, message.animationId(), message.loop(), message.playing());
        }
    }
}
