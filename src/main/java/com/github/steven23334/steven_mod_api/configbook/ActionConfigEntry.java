package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.Objects;

/**
 * 按钮配置项。点击后执行自定义动作，例如打开任意界面、打开链接等。
 */
public record ActionConfigEntry(Component name, Component description,
                                Component buttonLabel, Runnable action) implements ConfigEntry {

    public ActionConfigEntry {
        Objects.requireNonNull(name, "name");
        description = description == null ? Component.empty() : description;
        buttonLabel = buttonLabel == null
                ? Component.translatable("gui.steven_mod_api.config.open") : buttonLabel;
        action = action == null ? () -> { } : action;
    }
}
