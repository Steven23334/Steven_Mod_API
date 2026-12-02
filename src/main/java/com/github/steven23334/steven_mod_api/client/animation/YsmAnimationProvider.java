package com.github.steven23334.steven_mod_api.client.animation;

import com.github.steven23334.steven_mod_api.compat.tlm.TlmCompatHelper;
import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Yes Steve Model（YSM）动画提供者。
 *
 * <p>YSM 把轮盘动画的 ID 与显示名写在模型的 {@code ysm.json} 里，
 * 动画本体在 {@code extra.animation.json} 里。这里读取这些资源来生成列表，
 * 播放则交给 TLM 的 {@link IMaid#playRouletteAnim(String)}，由 YSM 自己同步。</p>
 */
public final class YsmAnimationProvider implements AnimationProvider {
    public static final String ID = "yes_steve_model";

    public static void register() {
        AnimationProviderRegistry.register(new YsmAnimationProvider());
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String modId() {
        return ID;
    }

    @Override
    public Component displayName() {
        return Component.translatable("gui.steven_mod_api.animation.provider.ysm");
    }

    @Override
    public ItemStack icon() {
        return new ItemStack(Items.PLAYER_HEAD);
    }

    @Override
    public boolean isAvailable(Entity target) {
        return target instanceof Mob mob && TlmCompatHelper.isYsmMaid(mob);
    }

    @Override
    public List<AnimationEntry> animations(Entity target) {
        if (!(target instanceof Mob mob)) {
            return List.of();
        }
        IMaid maid = IMaid.convert(mob);
        if (maid == null || maid.asStrictMaid() == null) {
            return List.of();
        }
        return YsmAnimationLoader.load(maid.getYsmModelId(), maid.getYsmModelName().getString());
    }
}
