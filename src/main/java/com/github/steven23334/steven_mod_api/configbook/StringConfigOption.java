package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 字符串配置项（文本框）。
 */
public record StringConfigOption(Component name, Component description,
                                 Supplier<String> getter, Consumer<String> setter,
                                 Runnable saveAction, int maxLength) implements ConfigEntry {

    public StringConfigOption {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(getter, "getter");
        Objects.requireNonNull(setter, "setter");
        if (maxLength <= 0) {
            maxLength = 256;
        }
        description = description == null ? Component.empty() : description;
        saveAction = saveAction == null ? () -> { } : saveAction;
    }

    public String get() {
        return Objects.requireNonNullElse(getter.get(), "");
    }

    /** 只修改值，不立即保存。 */
    public void set(String value) {
        setter.accept(value == null ? "" : value);
    }

    /** 调用保存回调。 */
    public void save() {
        saveAction.run();
    }
}
