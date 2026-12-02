package com.github.steven23334.steven_mod_api.configbook;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 枚举配置项（点击按钮循环切换）。
 */
public record EnumConfigOption<T>(Component name, Component description,
                                  List<ConfigEnumValue<T>> values,
                                  Supplier<T> getter, Consumer<T> setter,
                                  Runnable saveAction) implements ConfigEntry {

    public EnumConfigOption {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(getter, "getter");
        Objects.requireNonNull(setter, "setter");
        values = values == null ? List.of() : List.copyOf(values);
        description = description == null ? Component.empty() : description;
        saveAction = saveAction == null ? () -> { } : saveAction;
    }

    public T get() {
        T value = getter.get();
        if (value != null) {
            return value;
        }
        return values.isEmpty() ? null : values.getFirst().value();
    }

    /** 切换到下一个枚举值。 */
    public void cycle() {
        if (values.isEmpty()) {
            return;
        }
        T current = get();
        int index = 0;
        for (int i = 0; i < values.size(); i++) {
            if (Objects.equals(values.get(i).value(), current)) {
                index = i;
                break;
            }
        }
        setter.accept(values.get((index + 1) % values.size()).value());
    }

    /** 当前值对应的显示名称。 */
    public Component currentLabel() {
        T current = get();
        for (ConfigEnumValue<T> value : values) {
            if (Objects.equals(value.value(), current)) {
                return value.label();
            }
        }
        return values.isEmpty() ? Component.empty() : values.getFirst().label();
    }

    /** 只修改值，不立即保存。 */
    public void set(T value) {
        setter.accept(value);
    }

    /** 调用保存回调。 */
    public void save() {
        saveAction.run();
    }
}
