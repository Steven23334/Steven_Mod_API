package com.github.steven23334.steven_mod_api;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(StevenModAPI.MOD_ID);

    // 注册一个示例物品，作为标签页的图标和内容
    public static final DeferredItem<Item> ICON_ITEM =
            ITEMS.registerSimpleItem("icon_item", new Item.Properties());

    // 女仆动画魔杖：对女仆右键打开动画列表
    public static final DeferredItem<Item> ANIMATION_WAND =
            ITEMS.register("animation_wand", () -> new AnimationWandItem(new Item.Properties().stacksTo(1)));

    // Steven 的配置书：右键打开已注册模组的配置界面
    public static final DeferredItem<Item> CONFIG_BOOK =
            ITEMS.register("config_book", () -> new ConfigBookItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}