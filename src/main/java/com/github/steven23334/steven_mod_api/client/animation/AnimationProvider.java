package com.github.steven23334.steven_mod_api.client.animation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 客户端动画提供者。每个提供者代表一个“动画来源”，界面会按 {@link #modId()} 自动分组为标签页。
 *
 * <p>实现类可以注册到 {@link AnimationProviderRegistry}，也可以通过
 * {@code META-INF/services/com.github.steven23334.steven_mod_api.client.animation.AnimationProvider}
 * 被自动发现。</p>
 */
public interface AnimationProvider {

    /** 全局唯一的提供者 ID，例如 {@code touhou_little_maid}。 */
    String id();

    /** 提供者所属模组 ID，用于自动生成标签页。 */
    String modId();

    /** 提供者显示名称，仅在找不到模组显示名时作为标签页标题。 */
    Component displayName();

    /** 标签页图标。 */
    ItemStack icon();

    /** 该提供者是否对当前目标可用。只在客户端调用。 */
    boolean isAvailable(Entity target);

    /** 返回目标当前可播放的动画列表。只在客户端调用。 */
    List<AnimationEntry> animations(Entity target);

    /**
     * 收到服务端同步时的回调。默认什么都不做。
     *
     * @param loop    是否循环
     * @param playing true 表示播放，false 表示停止
     */
    default void onClientSync(Entity target, String animationId, boolean loop, boolean playing) {
    }
}
