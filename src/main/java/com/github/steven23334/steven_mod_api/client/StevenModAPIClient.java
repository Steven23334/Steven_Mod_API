package com.github.steven23334.steven_mod_api.client;

import com.github.steven23334.steven_mod_api.ModMenus;
import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.steven23334.steven_mod_api.client.animation.AnimationProvider;
import com.github.steven23334.steven_mod_api.client.animation.AnimationProviderRegistry;
import com.github.steven23334.steven_mod_api.client.animation.TlmAnimationProvider;
import com.github.steven23334.steven_mod_api.client.animation.YsmAnimationProvider;
import com.github.steven23334.steven_mod_api.client.compat.tlm.ApiContainerGui;
import com.github.steven23334.steven_mod_api.client.compat.tlm.TLMCompatInit;
import com.github.steven23334.steven_mod_api.client.screen.ApiScreenContributor;
import com.github.steven23334.steven_mod_api.client.screen.ApiScreenRegistry;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmPresence;
import com.github.steven23334.steven_mod_api.configbook.ConfigBookProvider;
import com.github.steven23334.steven_mod_api.configbook.ConfigBookRegistry;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import java.util.ServiceLoader;

@EventBusSubscriber(modid = StevenModAPI.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class StevenModAPIClient {
    private StevenModAPIClient() {}

    private static final String KEY_MAIN_SCREEN = "gui.steven_mod_api.main_screen";

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        if (!TlmPresence.isLoaded()) {
            return;
        }
        event.register(ModMenus.API_CONTAINER.get(), ApiContainerGui::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ApiScreenRegistry.register(new ApiScreenContributor() {
            @Override
            public String id() {
                return StevenModAPI.MOD_ID + ":main";
            }

            @Override
            public Component displayName() {
                return Component.translatable(KEY_MAIN_SCREEN);
            }

            @Override
            public java.util.function.Supplier<net.minecraft.client.gui.screens.Screen> screenFactory() {
                return () -> null;
            }
        });

        if (TlmPresence.isLoaded()) {
            TLMCompatInit.init();
            // TLM 自带的 GeckoLib 动画
            TlmAnimationProvider.register();
            // YSM 模型轮盘动画（只有装了 YSM 才注册）
            if (ModList.get().isLoaded(YsmAnimationProvider.ID)) {
                YsmAnimationProvider.register();
            }
        }

        // 允许其他模组通过 META-INF/services 自动注册动画提供者。
        try {
            for (AnimationProvider provider : ServiceLoader.load(AnimationProvider.class)) {
                AnimationProviderRegistry.register(provider);
            }
        } catch (Throwable throwable) {
            StevenModAPI.LOGGER.warn("Failed to discover animation providers via ServiceLoader", throwable);
        }

        // 允许其他模组通过 META-INF/services 自动注册配置书提供者。
        try {
            for (ConfigBookProvider provider : ServiceLoader.load(ConfigBookProvider.class)) {
                ConfigBookRegistry.register(provider);
            }
        } catch (Throwable throwable) {
            StevenModAPI.LOGGER.warn("Failed to discover config book providers via ServiceLoader", throwable);
        }
    }
}
