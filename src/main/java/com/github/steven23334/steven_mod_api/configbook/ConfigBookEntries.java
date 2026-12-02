package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * 创建配置项的便捷工厂。
 *
 * <p>所有文本参数都是 {@link Component}，推荐使用
 * {@link Component#translatable(String, Object...)} 提供翻译键。</p>
 */
public final class ConfigBookEntries {
    private ConfigBookEntries() {
    }

    public static BooleanConfigOption bool(Component name, Component description,
                                           Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return bool(name, description, getter, setter, () -> { });
    }

    public static BooleanConfigOption bool(Component name, Component description,
                                           Supplier<Boolean> getter, Consumer<Boolean> setter,
                                           Runnable save) {
        return new BooleanConfigOption(name, description, getter, setter, save);
    }

    public static IntConfigOption integer(Component name, Component description,
                                          int min, int max, int step,
                                          IntSupplier getter, IntConsumer setter) {
        return integer(name, description, min, max, step, getter, setter, () -> { });
    }

    public static IntConfigOption integer(Component name, Component description,
                                          int min, int max, int step,
                                          IntSupplier getter, IntConsumer setter,
                                          Runnable save) {
        return new IntConfigOption(name, description, min, max, step, getter, setter, save);
    }

    public static DoubleConfigOption decimal(Component name, Component description,
                                             double min, double max, double step,
                                             DoubleSupplier getter, DoubleConsumer setter) {
        return decimal(name, description, min, max, step, getter, setter, () -> { });
    }

    public static DoubleConfigOption decimal(Component name, Component description,
                                             double min, double max, double step,
                                             DoubleSupplier getter, DoubleConsumer setter,
                                             Runnable save) {
        return new DoubleConfigOption(name, description, min, max, step, getter, setter, save);
    }

    public static StringConfigOption string(Component name, Component description,
                                            Supplier<String> getter, Consumer<String> setter) {
        return string(name, description, getter, setter, () -> { }, 256);
    }

    public static StringConfigOption string(Component name, Component description,
                                            Supplier<String> getter, Consumer<String> setter,
                                            Runnable save, int maxLength) {
        return new StringConfigOption(name, description, getter, setter, save, maxLength);
    }

    public static <T> EnumConfigOption<T> enumOption(Component name, Component description,
                                                     List<ConfigEnumValue<T>> values,
                                                     Supplier<T> getter, Consumer<T> setter) {
        return enumOption(name, description, values, getter, setter, () -> { });
    }

    public static <T> EnumConfigOption<T> enumOption(Component name, Component description,
                                                     List<ConfigEnumValue<T>> values,
                                                     Supplier<T> getter, Consumer<T> setter,
                                                     Runnable save) {
        return new EnumConfigOption<>(name, description, values, getter, setter, save);
    }

    public static ActionConfigEntry action(Component name, Component description,
                                           Component buttonLabel, Runnable action) {
        return new ActionConfigEntry(name, description, buttonLabel, action);
    }

    public static JumpConfigEntry jumpToCategory(Component name, Component description,
                                                 Component buttonLabel,
                                                 String providerId, String categoryId) {
        return new JumpConfigEntry(name, description, buttonLabel, providerId, categoryId, null);
    }

    public static JumpConfigEntry jumpToProvider(Component name, Component description,
                                                 Component buttonLabel, String providerId) {
        return new JumpConfigEntry(name, description, buttonLabel, providerId, "", null);
    }

    public static JumpConfigEntry jumpCustom(Component name, Component description,
                                             Component buttonLabel, Runnable action) {
        return new JumpConfigEntry(name, description, buttonLabel, "", "", action);
    }
}
