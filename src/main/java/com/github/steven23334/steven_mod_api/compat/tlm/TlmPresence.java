package com.github.steven23334.steven_mod_api.compat.tlm;

import net.neoforged.fml.ModList;

/**
 * 只做 TLM 是否安装的判断，不加载任何 TLM 类。
 */
public final class TlmPresence {
    public static final String MOD_ID = "touhou_little_maid";

    private TlmPresence() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }
}
