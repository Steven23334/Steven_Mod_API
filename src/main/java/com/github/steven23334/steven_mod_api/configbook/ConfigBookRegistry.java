package com.github.steven23334.steven_mod_api.configbook;

import com.github.steven23334.steven_mod_api.StevenModAPI;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 配置书注册表。其他模组可以在自己的初始化阶段调用 {@link #register(ConfigBookProvider)}，
 * 也可以通过网络服务文件自动注册：
 *
 * <pre>{@code
 * META-INF/services/com.github.steven23334.steven_mod_api.configbook.ConfigBookProvider
 * }</pre>
 */
public final class ConfigBookRegistry {
    private static final Map<String, ConfigBookProvider> PROVIDERS = new LinkedHashMap<>();

    private ConfigBookRegistry() {
    }

    public static void register(ConfigBookProvider provider) {
        if (provider == null || provider.id() == null || provider.id().isBlank()) {
            return;
        }
        ConfigBookProvider previous = PROVIDERS.putIfAbsent(provider.id(), provider);
        if (previous != null) {
            StevenModAPI.LOGGER.warn("Duplicate config book provider id: {}", provider.id());
        }
    }

    /** 按注册顺序返回所有提供者。 */
    public static List<ConfigBookProvider> getProviders() {
        return List.copyOf(PROVIDERS.values());
    }

    public static ConfigBookProvider get(String id) {
        return id == null ? null : PROVIDERS.get(id);
    }

    /**
     * 查找指定模组/分类。categoryId 为空时返回第一个分类。
     */
    public static Optional<ConfigCategory> findCategory(String providerId, String categoryId) {
        ConfigBookProvider provider = get(providerId);
        if (provider == null) {
            return Optional.empty();
        }
        List<ConfigCategory> categories;
        try {
            categories = provider.categories();
        } catch (Throwable throwable) {
            StevenModAPI.LOGGER.warn("Config book provider {} failed to list categories",
                    provider.id(), throwable);
            return Optional.empty();
        }
        if (categories == null || categories.isEmpty()) {
            return Optional.empty();
        }
        if (categoryId == null || categoryId.isBlank()) {
            return Optional.of(categories.getFirst());
        }
        for (ConfigCategory category : categories) {
            if (category != null && categoryId.equals(category.id())) {
                return Optional.of(category);
            }
        }
        return Optional.empty();
    }
}
