package com.github.steven23334.steven_mod_api.client.animation;

import com.github.steven23334.steven_mod_api.StevenModAPI;
import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.AnimationManager;
import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.AnimationState;
import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.Priority;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.builder.ILoopType;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.core.event.predicate.AnimationEvent;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.file.AnimationFile;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;

/**
 * 把“当前正在播放的 TLM 动画”注入到 TLM 的主动画控制器。
 *
 * <p>TLM 的 {@link AnimationManager} 每帧按优先级遍历 {@link AnimationState}。
 * 这里注册一个最高优先级的动态状态：只要记录里有该女仆的播放请求，就让 TLM
 * 主动画控制器切换到对应动画；没有请求时返回 false，TLM 就会自然恢复走路/待机等动画。</p>
 */
public final class TlmAnimationController {
    private static final Map<UUID, Playback> PLAYING = new HashMap<>();
    private static long sequence;

    @Nullable
    private static DynamicState state;

    private TlmAnimationController() {
    }

    public static void init() {
        if (state != null) {
            return;
        }
        state = new DynamicState();
        AnimationManager.getInstance().register(state);
        StevenModAPI.LOGGER.debug("Registered TLM maid animation state");
    }

    public static void play(EntityMaid maid, String animationId, boolean loop) {
        if (maid == null || animationId == null || animationId.isBlank()) {
            return;
        }
        init();
        PLAYING.put(maid.getUUID(), new Playback(animationId, loop, ++sequence));
    }

    public static void stop(EntityMaid maid) {
        if (maid == null) {
            return;
        }
        PLAYING.remove(maid.getUUID());
        if (state != null) {
            state.appliedSequences.remove(maid.getUUID());
        }
    }

    public static boolean isPlaying(EntityMaid maid, String animationId) {
        Playback playback = maid == null ? null : PLAYING.get(maid.getUUID());
        return playback != null && playback.animationId.equals(animationId);
    }

    private record Playback(String animationId, boolean loop, long sequence) {
    }

    private static final class DynamicState extends AnimationState {
        private final Map<UUID, Long> appliedSequences = new HashMap<>();
        private String currentAnimation = "idle";
        private ILoopType currentLoop = ILoopType.EDefaultLoopTypes.LOOP;

        private DynamicState() {
            super("idle", ILoopType.EDefaultLoopTypes.LOOP, Priority.HIGHEST, (maid, event) -> false);
        }

        @Override
        public BiPredicate<IMaid, AnimationEvent<?>> getPredicate() {
            return this::test;
        }

        @Override
        public String getAnimationName() {
            return currentAnimation;
        }

        @Override
        public ILoopType getLoopType() {
            return currentLoop;
        }

        private boolean test(IMaid maid, AnimationEvent<?> event) {
            EntityMaid entity = maid == null ? null : maid.asStrictMaid();
            if (entity == null) {
                return false;
            }
            UUID uuid = entity.getUUID();
            Playback playback = PLAYING.get(uuid);
            if (playback == null) {
                appliedSequences.remove(uuid);
                return false;
            }
            AnimationFile file = TlmAnimationProvider.animationFile(maid);
            if (file == null || !file.animations().containsKey(playback.animationId)) {
                // 模型切换后动画不存在，自动停止，避免 TLM 每帧刷缺失动画的日志。
                PLAYING.remove(uuid);
                appliedSequences.remove(uuid);
                return false;
            }
            Long applied = appliedSequences.get(uuid);
            if (applied == null || applied.longValue() != playback.sequence) {
                appliedSequences.put(uuid, playback.sequence);
                // 同一个动画再次点击时强制重新开始（尤其是 PLAY_ONCE）。
                event.getController().markNeedsReload();
            }
            currentAnimation = playback.animationId;
            currentLoop = playback.loop ? ILoopType.EDefaultLoopTypes.LOOP
                    : ILoopType.EDefaultLoopTypes.PLAY_ONCE;
            return true;
        }
    }
}
