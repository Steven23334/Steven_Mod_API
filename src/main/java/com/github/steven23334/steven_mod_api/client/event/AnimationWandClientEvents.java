package com.github.steven23334.steven_mod_api.client.event;

import com.github.steven23334.steven_mod_api.ModItems;
import com.github.steven23334.steven_mod_api.client.MissingTlmScreen;
import com.github.steven23334.steven_mod_api.client.animation.AnimationBrowserScreen;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmCompatHelper;
import com.github.steven23334.steven_mod_api.compat.tlm.TlmPresence;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 客户端交互：右键女仆打开动画界面；未安装 TLM 时打开依赖提示界面。
 */
@EventBusSubscriber(modid = com.github.steven23334.steven_mod_api.StevenModAPI.MOD_ID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class AnimationWandClientEvents {
    private AnimationWandClientEvents() {
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!isWand(event.getItemStack()) || !event.getLevel().isClientSide()) {
            return;
        }
        if (!TlmPresence.isLoaded()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            openMissingScreen();
            return;
        }
        if (!(event.getTarget() instanceof Mob mob)) {
            return;
        }
        if (!TlmCompatHelper.isMaid(mob)) {
            event.getEntity().displayClientMessage(
                    Component.translatable("item.steven_mod_api.animation_wand.not_a_maid"), true);
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        Minecraft.getInstance().setScreen(new AnimationBrowserScreen(mob.getId()));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!isWand(event.getItemStack()) || !event.getLevel().isClientSide()) {
            return;
        }
        if (TlmPresence.isLoaded()) {
            return;
        }
        event.setUseBlock(TriState.FALSE);
        event.setUseItem(TriState.FALSE);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        openMissingScreen();
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!isWand(event.getItemStack()) || !event.getLevel().isClientSide()) {
            return;
        }
        if (!TlmPresence.isLoaded()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            openMissingScreen();
            return;
        }
        event.getEntity().displayClientMessage(
                Component.translatable("item.steven_mod_api.animation_wand.usage"), true);
    }

    private static boolean isWand(ItemStack stack) {
        return stack.is(ModItems.ANIMATION_WAND.get());
    }

    private static void openMissingScreen() {
        Minecraft.getInstance().setScreen(new MissingTlmScreen());
    }
}
