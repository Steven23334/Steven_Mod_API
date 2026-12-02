package com.github.steven23334.steven_mod_api.client.animation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.List;

/**
 * 一个标签页：同一个模组提供的所有动画提供者。
 */
public record AnimationTab(String modId, List<AnimationProvider> providers) {

    public Component title() {
        var container = ModList.get().getModContainerById(modId);
        if (container.isPresent()) {
            String name = container.get().getModInfo().getDisplayName();
            if (name != null && !name.isBlank()) {
                return Component.literal(name);
            }
        }
        return providers.isEmpty() ? Component.literal(modId) : providers.getFirst().displayName();
    }

    public ItemStack icon() {
        return providers.isEmpty() ? ItemStack.EMPTY : providers.getFirst().icon();
    }
}
