package com.github.steven23334.steven_mod_api.client.animation;

import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.builder.Animation;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.file.AnimationFile;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.resource.GeckoLibCache;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * 车万女仆（TLM）自带的 GeckoLib 动画提供者。
 *
 * <p>动画列表直接从女仆当前模型的 GeckoLib 动画文件读取；
 * 实际播放通过 {@link TlmAnimationController} 注入到 TLM 的主动画控制器。</p>
 */
public final class TlmAnimationProvider implements AnimationProvider {
    public static final String ID = "touhou_little_maid";

    public static void register() {
        AnimationProviderRegistry.register(new TlmAnimationProvider());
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
        return Component.translatable("gui.steven_mod_api.animation.provider.tlm");
    }

    @Override
    public ItemStack icon() {
        return new ItemStack(Items.PAPER);
    }

    @Override
    public boolean isAvailable(Entity target) {
        if (!(target instanceof Mob mob)) {
            return false;
        }
        IMaid maid = IMaid.convert(mob);
        return maid != null && maid.asStrictMaid() != null && !maid.isYsmModel();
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
        AnimationFile file = animationFile(maid);
        if (file == null || file.animations().isEmpty()) {
            return List.of();
        }
        List<AnimationEntry> entries = new ArrayList<>(file.animations().size());
        file.animations().entrySet().stream()
                .sorted((left, right) -> left.getKey().compareTo(right.getKey()))
                .forEach(entry -> {
                    String name = entry.getKey();
                    if (name == null || name.isBlank() || "empty".equals(name)) {
                        return;
                    }
                    Animation animation = entry.getValue();
                    boolean loop = animation != null && animation.loop != null
                            && animation.loop.isRepeatingAfterEnd();
                    float duration = animation == null ? 0.0F : (float) (animation.animationLength / 20.0D);
                    entries.add(new AnimationEntry(name, Component.literal(name), loop, duration));
                });
        return entries;
    }

    @Override
    public void onClientSync(Entity target, String animationId, boolean loop, boolean playing) {
        if (!(target instanceof EntityMaid maid)) {
            return;
        }
        if (playing) {
            TlmAnimationController.play(maid, animationId, loop);
        } else {
            TlmAnimationController.stop(maid);
        }
    }

    /**
     * 获取女仆当前模型对应的 GeckoLib 动画文件。模型 ID 既可能是完整 ResourceLocation，
     * 也可能是缺省命名空间的字符串。
     */
    public static AnimationFile animationFile(IMaid maid) {
        if (maid == null) {
            return null;
        }
        String modelId = maid.getModelId();
        if (modelId == null || modelId.isBlank()) {
            return null;
        }
        var animations = GeckoLibCache.getInstance().getAnimations();
        ResourceLocation id = ResourceLocation.tryParse(modelId);
        if (id != null) {
            AnimationFile file = animations.get(id);
            if (file != null) {
                return file;
            }
        }
        id = ResourceLocation.tryParse(ID + ":" + modelId);
        return id == null ? null : animations.get(id);
    }
}
