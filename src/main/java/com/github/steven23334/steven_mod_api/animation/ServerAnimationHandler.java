package com.github.steven23334.steven_mod_api.animation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * 服务端动画处理器。由动画提供者（模组）注册，在收到客户端播放/停止请求时调用。
 */
public interface ServerAnimationHandler {

    /**
     * 播放动画。
     *
     * @param player      发起请求的玩家
     * @param target      目标实体
     * @param animationId 动画 ID
     * @param loop        是否循环
     */
    void play(ServerPlayer player, Entity target, String animationId, boolean loop);

    /**
     * 停止动画。
     */
    default void stop(ServerPlayer player, Entity target) {
    }
}
