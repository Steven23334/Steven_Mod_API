package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 布尔配置项（开/关按钮）。
 */
public record BooleanConfigOption(Component name, Component description,
                                  Supplier<Boolean> getter, Consumer<Boolean> setter,
                                  Runnable saveAction) implements ConfigEntry {

    public BooleanConfigOption {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(getter, "getter");
        Objects.requireNonNull(setter, "setter");
        description = description == null ? Component.empty() : description;
        saveAction = saveAction == null ? () -> { } : saveAction;
    }

    public boolean get() {
        return Boolean.TRUE.equals(getter.get());
    }

    /** 只修改值，不立即保存。 */
    public void set(boolean value) {
        setter.accept(value);
    }

    /** 调用保存回调。 */
    public void save() {
        saveAction.run();
    }
}
