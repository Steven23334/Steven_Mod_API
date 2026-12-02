package com.github.steven23334.steven_mod_api.compat.tlm;

import com.github.steven23334.steven_mod_api.animation.ServerAnimationHandler;
import com.github.steven23334.steven_mod_api.animation.ServerAnimationRegistry;
import com.github.steven23334.steven_mod_api.network.AnimationSyncS2CPacket;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * TLM 女仆动画与 YSM 轮盘动画的服务端处理器。
 *
 * <p>TLM 自己的 GeckoLib 动画在客户端求值，所以服务端只需要广播同步包；
 * YSM 的轮盘动画则由 TLM 自带的 {@code SyncYsmMaidDataPackage} 负责同步。</p>
 */
public final class TlmAnimationServerHandler implements ServerAnimationHandler {
    public static final String TLM_PROVIDER = "touhou_little_maid";
    public static final String YSM_PROVIDER = "yes_steve_model";

    private final String providerId;

    private TlmAnimationServerHandler(String providerId) {
        this.providerId = providerId;
    }

    public static void register() {
        ServerAnimationRegistry.register(TLM_PROVIDER, new TlmAnimationServerHandler(TLM_PROVIDER));
        ServerAnimationRegistry.register(YSM_PROVIDER, new TlmAnimationServerHandler(YSM_PROVIDER));
    }

    @Override
    public void play(ServerPlayer player, Entity target, String animationId, boolean loop) {
        if (!(target instanceof EntityMaid maid) || !canControl(player, maid)) {
            return;
        }
        if (YSM_PROVIDER.equals(this.providerId)) {
            if (maid.isYsmModel()) {
                maid.playRouletteAnim(animationId);
            }
            return;
        }
        if (maid.isYsmModel()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(maid,
                new AnimationSyncS2CPacket(maid.getId(), TLM_PROVIDER, animationId, loop, true));
    }

    @Override
    public void stop(ServerPlayer player, Entity target) {
        if (!(target instanceof EntityMaid maid) || !canControl(player, maid)) {
            return;
        }
        if (YSM_PROVIDER.equals(this.providerId)) {
            if (maid.isYsmModel()) {
                maid.stopRouletteAnim();
            }
            return;
        }
        if (maid.isYsmModel()) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(maid,
                new AnimationSyncS2CPacket(maid.getId(), TLM_PROVIDER, "", false, false));
    }

    private static boolean canControl(ServerPlayer player, EntityMaid maid) {
        return maid.isOwnedBy(player) || player.isCreative() || player.hasPermissions(2);
    }
}
