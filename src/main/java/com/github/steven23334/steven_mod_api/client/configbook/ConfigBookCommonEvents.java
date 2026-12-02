package com.github.steven23334.steven_mod_api.client.configbook;

import com.github.steven23334.steven_mod_api.ModItems;
import com.github.steven23334.steven_mod_api.StevenModAPI;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 服务端取消配置书的原版交互，避免客户端打开配置书时服务端同时打开箱子/触发实体交互。
 */
@EventBusSubscriber(modid = StevenModAPI.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class ConfigBookCommonEvents {
    private ConfigBookCommonEvents() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!isBook(event.getItemStack()) || event.getLevel().isClientSide()) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!isBook(event.getItemStack()) || event.getLevel().isClientSide()) {
            return;
        }
        event.setUseBlock(TriState.FALSE);
        event.setUseItem(TriState.FALSE);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!isBook(event.getItemStack()) || event.getLevel().isClientSide()) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static boolean isBook(ItemStack stack) {
        return stack.is(ModItems.CONFIG_BOOK.get());
    }
}
