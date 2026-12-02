package com.github.steven23334.steven_mod_api.client.animation;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 客户端动画提供者注册表。界面根据提供者的 {@code modId} 自动分组为标签页。
 */
public final class AnimationProviderRegistry {
    private static final Map<String, AnimationProvider> PROVIDERS = new LinkedHashMap<>();

    private AnimationProviderRegistry() {
    }

    public static void register(AnimationProvider provider) {
        if (provider == null || provider.id() == null || provider.id().isBlank()) {
            return;
        }
        AnimationProvider previous = PROVIDERS.put(provider.id(), provider);
        if (previous != null) {
            StevenModAPI.LOGGER.warn("Duplicate animation provider id: {}", provider.id());
        }
    }

    public static AnimationProvider get(String id) {
        return id == null ? null : PROVIDERS.get(id);
    }

    public static List<AnimationProvider> getAll() {
        return List.copyOf(PROVIDERS.values());
    }

    /** 返回对目标可用的提供者。单个提供者出错不会影响其他提供者。 */
    public static List<AnimationProvider> getAvailable(Entity target) {
        List<AnimationProvider> result = new ArrayList<>();
        for (AnimationProvider provider : PROVIDERS.values()) {
            try {
                if (provider.isAvailable(target)) {
                    result.add(provider);
                }
            } catch (Throwable throwable) {
                StevenModAPI.LOGGER.warn("Animation provider {} failed availability check", provider.id(), throwable);
            }
        }
        return result;
    }

    /** 按模组分组，得到浏览器标签页顺序。 */
    public static List<AnimationTab> getTabs(Entity target) {
        Map<String, List<AnimationProvider>> grouped = new LinkedHashMap<>();
        for (AnimationProvider provider : getAvailable(target)) {
            String modId = provider.modId();
            if (modId == null || modId.isBlank()) {
                modId = provider.id();
            }
            grouped.computeIfAbsent(modId, key -> new ArrayList<>()).add(provider);
        }
        List<AnimationTab> tabs = new ArrayList<>(grouped.size());
        grouped.forEach((modId, providers) -> tabs.add(new AnimationTab(modId, List.copyOf(providers))));
        return tabs;
    }
}
