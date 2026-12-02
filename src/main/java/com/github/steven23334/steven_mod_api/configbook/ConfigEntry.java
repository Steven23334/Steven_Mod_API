package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

/**
 * 配置书中的一条配置项。
 *
 * <p>配置书内置了布尔、整数、浮点、字符串、枚举、按钮和跳转几种配置项。
 * 其他模组也可以自行实现这个接口来扩展显示内容；未知类型会显示为“不支持的配置项”。</p>
 *
 * <p>所有文本字段都使用 {@link Component}，因此可以直接使用
 * {@link Component#translatable(String, Object...)} 来提供翻译键。</p>
 */
public interface ConfigEntry {

    /** 配置项名称。 */
    Component name();

    /** 配置项描述。没有描述时返回空 Component。 */
    Component description();
}
