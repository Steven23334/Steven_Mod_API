package com.github.steven23334.steven_mod_api.compat.tlm;

import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import net.minecraft.world.entity.Mob;

/**
 * TLM API 的安全包装。只有在 TLM 已安装时才会被调用。
 */
public final class TlmCompatHelper {
    private TlmCompatHelper() {
    }

    public static boolean isMaid(Mob mob) {
        if (mob == null) {
            return false;
        }
        IMaid maid = IMaid.convert(mob);
        return maid != null && maid.asStrictMaid() != null;
    }

    public static boolean isYsmMaid(Mob mob) {
        if (mob == null) {
            return false;
        }
        IMaid maid = IMaid.convert(mob);
        return maid != null && maid.asStrictMaid() != null && maid.isYsmModel();
    }
}
