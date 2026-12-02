package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.Objects;

/**
 * 跳转配置项。支持三种跳转方式：
 * <ul>
 *     <li>跳到指定模组的指定分类；</li>
 *     <li>跳到指定模组的第一个分类；</li>
 *     <li>执行自定义动作（例如打开开发者自己的 Screen）。</li>
 * </ul>
 *
 * <p>按钮文字、名称、描述都使用 {@link Component}，因此支持翻译键。</p>
 */
public record JumpConfigEntry(Component name, Component description,
                              Component buttonLabel, String targetProviderId,
                              String targetCategoryId, Runnable customAction) implements ConfigEntry {

    public JumpConfigEntry {
        Objects.requireNonNull(name, "name");
        description = description == null ? Component.empty() : description;
        buttonLabel = buttonLabel == null
                ? Component.translatable("gui.steven_mod_api.config.open") : buttonLabel;
        if (customAction == null && (targetProviderId == null || targetProviderId.isBlank())) {
            targetProviderId = "";
        }
        targetCategoryId = targetCategoryId == null ? "" : targetCategoryId;
    }

    public boolean isCustomAction() {
        return customAction != null;
    }
}
