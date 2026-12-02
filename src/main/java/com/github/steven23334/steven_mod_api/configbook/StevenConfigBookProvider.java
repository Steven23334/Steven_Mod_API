package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * 本模组自带的示例配置提供者，用来展示配置书 API 的全部控件类型。
 * 这些示例值保存在内存中，不会写入磁盘。
 */
public final class StevenConfigBookProvider implements ConfigBookProvider {
    private static boolean demoTips = true;
    private static int demoPageSize = 6;
    private static double demoOpacity = 0.8D;
    private static DemoTheme demoTheme = DemoTheme.LIGHT;
    private static String demoWelcome = "Hello from Steven's Mod API!";

    @Override
    public String id() {
        return "steven_mod_api";
    }

    @Override
    public Component displayName() {
        return Component.translatable("config.steven_mod_api.title");
    }

    @Override
    public Component description() {
        return Component.translatable("config.steven_mod_api.description");
    }

    @Override
    public ItemStack icon() {
        return new ItemStack(Items.WRITABLE_BOOK);
    }

    @Override
    public List<ConfigCategory> categories() {
        return List.of(generalCategory(), aboutCategory());
    }

    private ConfigCategory generalCategory() {
        return new ConfigCategory(
                "general",
                Component.translatable("config.steven_mod_api.category.general"),
                Component.translatable("config.steven_mod_api.category.general.desc"),
                List.of(
                        ConfigBookEntries.bool(
                                Component.translatable("config.steven_mod_api.option.show_tips"),
                                Component.translatable("config.steven_mod_api.option.show_tips.desc"),
                                () -> demoTips,
                                value -> demoTips = value),
                        ConfigBookEntries.integer(
                                Component.translatable("config.steven_mod_api.option.page_size"),
                                Component.translatable("config.steven_mod_api.option.page_size.desc"),
                                2, 10, 1,
                                () -> demoPageSize,
                                value -> demoPageSize = value),
                        ConfigBookEntries.decimal(
                                Component.translatable("config.steven_mod_api.option.opacity"),
                                Component.translatable("config.steven_mod_api.option.opacity.desc"),
                                0.2D, 1.0D, 0.05D,
                                () -> demoOpacity,
                                value -> demoOpacity = value),
                        ConfigBookEntries.enumOption(
                                Component.translatable("config.steven_mod_api.option.theme"),
                                Component.translatable("config.steven_mod_api.option.theme.desc"),
                                List.of(
                                        new ConfigEnumValue<>(DemoTheme.LIGHT,
                                                Component.translatable("config.steven_mod_api.option.theme.light")),
                                        new ConfigEnumValue<>(DemoTheme.DARK,
                                                Component.translatable("config.steven_mod_api.option.theme.dark"))),
                                () -> demoTheme,
                                value -> demoTheme = value),
                        ConfigBookEntries.string(
                                Component.translatable("config.steven_mod_api.option.welcome"),
                                Component.translatable("config.steven_mod_api.option.welcome.desc"),
                                () -> demoWelcome,
                                value -> demoWelcome = value,
                                () -> { },
                                64),
                        ConfigBookEntries.jumpToCategory(
                                Component.translatable("config.steven_mod_api.option.about_jump"),
                                Component.translatable("config.steven_mod_api.option.about_jump.desc"),
                                Component.translatable("config.steven_mod_api.option.about_jump.button"),
                                "steven_mod_api", "about")));
    }

    private ConfigCategory aboutCategory() {
        return new ConfigCategory(
                "about",
                Component.translatable("config.steven_mod_api.category.about"),
                Component.translatable("config.steven_mod_api.category.about.desc"),
                List.of(
                        ConfigBookEntries.action(
                                Component.translatable("config.steven_mod_api.option.reset"),
                                Component.translatable("config.steven_mod_api.option.reset.desc"),
                                Component.translatable("config.steven_mod_api.option.reset.button"),
                                StevenConfigBookProvider::resetDemoValues),
                        ConfigBookEntries.action(
                                Component.translatable("config.steven_mod_api.option.project_page"),
                                Component.translatable("config.steven_mod_api.option.project_page.desc"),
                                Component.translatable("config.steven_mod_api.option.project_page.button"),
                                () -> Util.getPlatform().openUri("https://github.com/Steven23334/Steven_Mod_API")),
                        ConfigBookEntries.jumpToCategory(
                                Component.translatable("config.steven_mod_api.option.back_general"),
                                Component.translatable("config.steven_mod_api.option.back_general.desc"),
                                Component.translatable("config.steven_mod_api.option.back_general.button"),
                                "steven_mod_api", "general")));
    }

    private static void resetDemoValues() {
        demoTips = true;
        demoPageSize = 6;
        demoOpacity = 0.8D;
        demoTheme = DemoTheme.LIGHT;
        demoWelcome = "Hello from Steven's Mod API!";
    }

    public enum DemoTheme {
        LIGHT,
        DARK
    }
}
