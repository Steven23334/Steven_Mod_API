package com.github.steven23334.steven_mod_api.animation;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 服务端动画处理器注册表。动画提供者可以用自己的 provider id 注册处理器。
 */
public final class ServerAnimationRegistry {
    private static final Map<String, ServerAnimationHandler> HANDLERS = new LinkedHashMap<>();

    private ServerAnimationRegistry() {
    }

    public static void register(String providerId, ServerAnimationHandler handler) {
        if (providerId == null || providerId.isBlank() || handler == null) {
            return;
        }
        HANDLERS.put(providerId, handler);
    }

    public static ServerAnimationHandler get(String providerId) {
        return providerId == null ? null : HANDLERS.get(providerId);
    }

    public static boolean contains(String providerId) {
        return providerId != null && HANDLERS.containsKey(providerId);
    }
}
