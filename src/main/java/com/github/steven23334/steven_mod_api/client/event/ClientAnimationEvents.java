package com.github.steven23334.steven_mod_api.client.event;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.steven23334.steven_mod_api.client.animation.TlmAnimationController;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmPresence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 在第一帧客户端 tick 时注册 TLM 动态动画状态。
 *
 * <p>不在 FMLClientSetupEvent 里注册，是因为 TLM 自己也会在 setup 的 enqueueWork 中
 * 往同一个 AnimationManager 注册默认状态；等第一帧再注册可以保证我们的状态排在它后面，
 * 从而让死亡/睡觉等最高优先级状态仍然能覆盖手动播放的动画。</p>
 */
@EventBusSubscriber(modid = StevenModAPI.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientAnimationEvents {
    private static boolean initialized;

    private ClientAnimationEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (initialized) {
            return;
        }
        initialized = true;
        if (TlmPresence.isLoaded()) {
            TlmAnimationController.init();
        }
    }
}
