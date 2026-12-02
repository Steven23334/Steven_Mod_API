package com.github.steven23334.steven_mod_api.client.event;

import com.github.steven23334.steven_mod_api.ModItems;
import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmCompatHelper;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmPresence;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 服务端交互：阻止 TLM 原本的女仆交互，避免右键动画魔杖时打开女仆主界面。
 * 未安装 TLM 时也取消交互，防止客户端已经显示提示界面而服务端还执行了方块/物品逻辑。
 */
@EventBusSubscriber(modid = StevenModAPI.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class AnimationWandCommonEvents {
    private AnimationWandCommonEvents() {
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!isWand(event.getItemStack()) || event.getLevel().isClientSide()) {
            return;
        }
        if (!TlmPresence.isLoaded()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (event.getTarget() instanceof Mob mob && TlmCompatHelper.isMaid(mob)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!isWand(event.getItemStack()) || event.getLevel().isClientSide()) {
            return;
        }
        if (!TlmPresence.isLoaded()) {
            event.setUseBlock(TriState.FALSE);
            event.setUseItem(TriState.FALSE);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static boolean isWand(ItemStack stack) {
        return stack.is(ModItems.ANIMATION_WAND.get());
    }
}
