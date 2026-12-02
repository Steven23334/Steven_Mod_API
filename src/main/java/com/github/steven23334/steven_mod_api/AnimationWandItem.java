package com.github.steven23334.steven_mod_api;

import com.github.steven23334.steven_mod_api.compat.tlm.TlmPresence;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 女仆动画魔杖。真正播放动画的逻辑在客户端界面和服务端数据包处理器里。
 */
public class AnimationWandItem extends Item {
    public AnimationWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.steven_mod_api.animation_wand.desc")
                .withStyle(ChatFormatting.GRAY));
        if (!TlmPresence.isLoaded()) {
            tooltip.add(Component.translatable("item.steven_mod_api.animation_wand.missing_tlm")
                    .withStyle(ChatFormatting.RED));
        }
    }
}
