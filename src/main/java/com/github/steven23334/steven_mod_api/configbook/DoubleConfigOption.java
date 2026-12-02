package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Objects;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/**
 * 浮点配置项（滑动条）。
 */
public record DoubleConfigOption(Component name, Component description,
                                 double min, double max, double step,
                                 DoubleSupplier getter, DoubleConsumer setter,
                                 Runnable saveAction) implements ConfigEntry {

    public DoubleConfigOption {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(getter, "getter");
        Objects.requireNonNull(setter, "setter");
        if (max < min) {
            double swap = min;
            min = max;
            max = swap;
        }
        if (step <= 0.0D) {
            step = 0.1D;
        }
        description = description == null ? Component.empty() : description;
        saveAction = saveAction == null ? () -> { } : saveAction;
    }

    public double get() {
        return Mth.clamp(getter.getAsDouble(), min, max);
    }

    /** 只修改值，不立即保存。 */
    public void set(double value) {
        double clamped = Mth.clamp(value, min, max);
        double steps = Math.round((clamped - min) / step);
        double rounded = Mth.clamp(min + steps * step, min, max);
        setter.accept(rounded);
    }

    /** 调用保存回调。 */
    public void save() {
        saveAction.run();
    }
}
