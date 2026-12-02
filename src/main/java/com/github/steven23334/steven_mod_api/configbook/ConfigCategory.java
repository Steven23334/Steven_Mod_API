package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;

/**
 * 一个配置分类（类似 NeoForge 配置界面的左侧分类）。
 *
 * @param id          分类 ID，用于跳转
 * @param title       分类标题，支持翻译键
 * @param description 分类描述，支持翻译键
 * @param entries     分类下的配置项
 */
public record ConfigCategory(String id, Component title, Component description, List<ConfigEntry> entries) {

    public ConfigCategory {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        description = description == null ? Component.empty() : description;
        entries = entries == null ? List.of() : List.copyOf(entries);
    }

    public ConfigCategory(String id, Component title, List<ConfigEntry> entries) {
        this(id, title, Component.empty(), entries);
    }

    public ConfigCategory(String id, String titleTranslationKey, List<ConfigEntry> entries) {
        this(id, Component.translatable(titleTranslationKey), entries);
    }
}
