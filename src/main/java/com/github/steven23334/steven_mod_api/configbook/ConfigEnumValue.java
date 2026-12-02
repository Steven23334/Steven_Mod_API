package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.Objects;

/**
 * 枚举配置项的一个可选值。
 *
 * @param value 实际值
 * @param label 显示名称，支持翻译键
 */
public record ConfigEnumValue<T>(T value, Component label) {

    public ConfigEnumValue {
        Objects.requireNonNull(value, "value");
        label = label == null ? Component.literal(String.valueOf(value)) : label;
    }
}
