package com.github.steven23334.steven_mod_api.client.configbook;

import com.github.steven23334.steven_mod_api.ModItems;
import com.github.steven23334.steven_mod_api.StevenModAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 右键配置书时打开配置界面。
 */
@EventBusSubscriber(modid = StevenModAPI.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ConfigBookClientEvents {
    private ConfigBookClientEvents() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!isBook(event.getItemStack()) || !event.getLevel().isClientSide()) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        open();
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!isBook(event.getItemStack()) || !event.getLevel().isClientSide()) {
            return;
        }
        event.setUseBlock(TriState.FALSE);
        event.setUseItem(TriState.FALSE);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        open();
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!isBook(event.getItemStack()) || !event.getLevel().isClientSide()) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        open();
    }

    private static boolean isBook(ItemStack stack) {
        return stack.is(ModItems.CONFIG_BOOK.get());
    }

    private static void open() {
        Minecraft.getInstance().setScreen(new ConfigBookScreen());
    }
}
