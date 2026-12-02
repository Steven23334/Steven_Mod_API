package com.github.steven23334.steven_mod_api;

import com.github.steven23334.steven_mod_api.compat.tlm.TlmAnimationServerHandler;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmPresence;
import com.github.steven23334.steven_mod_api.configbook.ConfigBookRegistry;
import com.github.steven23334.steven_mod_api.configbook.StevenConfigBookProvider;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(StevenModAPI.MOD_ID)
public class StevenModAPI {
    public static final String MOD_ID = "steven_mod_api";
    public static final Logger LOGGER = LogUtils.getLogger();

    public StevenModAPI(IEventBus modEventBus) {
        // 注册创造模式标签页
        ModCreativeModeTabs.register(modEventBus);
        // 注册物品
        ModItems.register(modEventBus);
        // 客户端界面注册在 StevenModAPIClient 里通过 @EventBusSubscriber 完成
        ModMenus.register(modEventBus);

        // 配置书示例提供者，同时展示 API 的完整用法
        ConfigBookRegistry.register(new StevenConfigBookProvider());

        // TLM 的动画桥接只在其存在时注册，避免加载 TLM 类
        if (TlmPresence.isLoaded()) {
            TlmAnimationServerHandler.register();
        }
    }
}
