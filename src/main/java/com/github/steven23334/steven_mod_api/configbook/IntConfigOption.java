package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * 整数配置项（滑动条）。
 */
public record IntConfigOption(Component name, Component description,
                              int min, int max, int step,
                              IntSupplier getter, IntConsumer setter,
                              Runnable saveAction) implements ConfigEntry {

    public IntConfigOption {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(getter, "getter");
        Objects.requireNonNull(setter, "setter");
        if (max < min) {
            int swap = min;
            min = max;
            max = swap;
        }
        if (step <= 0) {
            step = 1;
        }
        description = description == null ? Component.empty() : description;
        saveAction = saveAction == null ? () -> { } : saveAction;
    }

    public int get() {
        return Mth.clamp(getter.getAsInt(), min, max);
    }

    /** 只修改值，不立即保存。 */
    public void set(int value) {
        int clamped = Mth.clamp(value, min, max);
        int steps = Math.round((float) (clamped - min) / step);
        int rounded = Mth.clamp(min + steps * step, min, max);
        setter.accept(rounded);
    }

    /** 调用保存回调。 */
    public void save() {
        saveAction.run();
    }
}
