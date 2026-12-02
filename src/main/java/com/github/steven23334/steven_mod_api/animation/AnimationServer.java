package com.github.steven23334.steven_mod_api.animation;

import com.github.steven23334.steven_mod_api.network.AnimationSyncS2CPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 服务端动画请求入口。只做基础校验，然后把请求交给对应模组注册的处理器。
 */
public final class AnimationServer {
    private static final double MAX_DISTANCE_SQR = 64.0D;
    private static final int MAX_ANIMATION_ID_LENGTH = 256;

    private AnimationServer() {
    }

    public static void play(ServerPlayer player, int entityId, String providerId, String animationId, boolean loop) {
        Entity target = resolveTarget(player, entityId);
        if (target == null || providerId == null || providerId.isBlank()) {
            return;
        }
        if (animationId == null || animationId.isBlank() || animationId.length() > MAX_ANIMATION_ID_LENGTH) {
            return;
        }
        ServerAnimationHandler handler = ServerAnimationRegistry.get(providerId);
        if (handler != null) {
            handler.play(player, target, animationId, loop);
            return;
        }
        // 没有服务端处理器时，退化为广播给所有正在追踪该实体的客户端。
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,
                new AnimationSyncS2CPacket(target.getId(), providerId, animationId, loop, true));
    }

    public static void stop(ServerPlayer player, int entityId, String providerId) {
        Entity target = resolveTarget(player, entityId);
        if (target == null || providerId == null || providerId.isBlank()) {
            return;
        }
        ServerAnimationHandler handler = ServerAnimationRegistry.get(providerId);
        if (handler != null) {
            handler.stop(player, target);
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,
                new AnimationSyncS2CPacket(target.getId(), providerId, "", false, false));
    }

    private static Entity resolveTarget(ServerPlayer player, int entityId) {
        if (player == null) {
            return null;
        }
        Entity target = player.serverLevel().getEntity(entityId);
        if (target == null || !target.isAlive()) {
            return null;
        }
        if (player.distanceToSqr(target) > MAX_DISTANCE_SQR) {
            return null;
        }
        return target;
    }
}
