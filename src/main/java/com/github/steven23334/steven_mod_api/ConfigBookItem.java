package com.github.steven23334.steven_mod_api;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Steven 的配置书。右键打开配置界面；界面逻辑在客户端。
 */
public class ConfigBookItem extends Item {
    public ConfigBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.steven_mod_api.config_book.desc")
                .withStyle(ChatFormatting.GRAY));
    }
}
