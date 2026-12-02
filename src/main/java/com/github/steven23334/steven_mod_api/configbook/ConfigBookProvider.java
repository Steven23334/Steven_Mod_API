package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 配置书的一个“模组页”。配置书顶部会按这个接口自动生成模组卡片，
 * 默认每页显示两个模组，模组过多时出现翻页按钮。
 *
 * <p>实现类可以手动注册到 {@link ConfigBookRegistry}，也可以通过
 * {@code META-INF/services/com.github.steven23334.steven_mod_api.configbook.ConfigBookProvider}
 * 自动发现。</p>
 */
public interface ConfigBookProvider {

    /** 唯一 ID，通常使用模组 ID。 */
    String id();

    /**
     * 模组显示名称。默认使用 {@code config.<id>.title} 作为翻译键；
     * 开发者可以覆盖它来完全自定义名称。
     */
    default Component displayName() {
        return Component.translatable("config." + id() + ".title");
    }

    /** 模组描述，显示在模组卡片提示中。 */
    default Component description() {
        return Component.empty();
    }

    /** 模组图标。返回空物品堆叠时，配置书会使用默认图标。 */
    default ItemStack icon() {
        return ItemStack.EMPTY;
    }

    /** 该模组提供的配置分类。 */
    List<ConfigCategory> categories();
}
