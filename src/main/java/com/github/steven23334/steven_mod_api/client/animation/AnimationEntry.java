package com.github.steven23334.steven_mod_api.client.animation;

import net.minecraft.network.chat.Component;

/**
 * 一条可播放的动画。
 *
 * @param id              动画 ID（传给提供者的字符串）
 * @param displayName     显示名称
 * @param loop            是否循环
 * @param durationSeconds 动画时长（秒），0 表示未知
 */
public record AnimationEntry(String id, Component displayName, boolean loop, float durationSeconds) {
    public AnimationEntry(String id, Component displayName) {
        this(id, displayName, true, 0.0F);
    }
}
