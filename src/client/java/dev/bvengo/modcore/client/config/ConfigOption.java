package dev.bvengo.modcore.client.config;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.KeyEvent;

/** A live setting binding with independent default and screen-opening values. */
public final class ConfigOption<T> {
    private final String key;
    private final Supplier<T> getter;
    private final Consumer<T> setter;
    private final T defaultValue;
    private final T initialValue;
    private final WidgetFactory<T> factory;
    private final BooleanSupplier available;

    private ConfigOption(String key, Supplier<T> getter, Consumer<T> setter, T defaultValue,
            WidgetFactory<T> factory, BooleanSupplier available) {
        this.key = Objects.requireNonNull(key);
        this.getter = Objects.requireNonNull(getter);
        this.setter = Objects.requireNonNull(setter);
        this.defaultValue = Objects.requireNonNull(defaultValue);
        this.initialValue = getter.get();
        this.factory = factory;
        this.available = Objects.requireNonNull(available);
    }

    /** Creates a native on/off button. */
    public static ConfigOption<Boolean> toggle(String key, Supplier<Boolean> getter,
            Consumer<Boolean> setter, boolean defaultValue) {
        return new ConfigOption<>(key, getter, setter, defaultValue, (option, x, y, width) ->
                Button.builder(option.message(Component.translatable(option.getter.get() ? "options.on" : "options.off")),
                        button -> {
                            option.setter.accept(!option.getter.get());
                            button.setMessage(option.message(Component.translatable(option.getter.get() ? "options.on" : "options.off")));
                        }).bounds(x, y, width, 20).build(), () -> true);
    }

    /** Creates a native cycling button with consumer-owned value labels. */
    public static <E extends Enum<E>> ConfigOption<E> enumeration(String key, Supplier<E> getter,
            Consumer<E> setter, E defaultValue, Function<E, Component> label) {
        E[] values = defaultValue.getDeclaringClass().getEnumConstants();

        return new ConfigOption<>(key, getter, setter, defaultValue, (option, x, y, width) ->
                Button.builder(option.message(label.apply(option.getter.get())), button -> {
                    E next = values[(option.getter.get().ordinal() + 1) % values.length];
                    option.setter.accept(next);
                    button.setMessage(option.message(label.apply(next)));
                }).bounds(x, y, width, 20).build(), () -> true);
    }

    /** Creates an integer slider, including native keyboard input and narration. */
    public static ConfigOption<Integer> integer(String key, Supplier<Integer> getter,
            Consumer<Integer> setter, int defaultValue, int minimum, int maximum, BooleanSupplier available) {
        if (minimum >= maximum) {
            throw new IllegalArgumentException("Minimum must be less than maximum");
        }

        return new ConfigOption<>(key, getter, setter, defaultValue,
                (option, x, y, width) -> new IntegerSlider(option, x, y, width, minimum, maximum), available);
    }

    /** Returns the consumer's translation and preview selection key. */
    public String key() {
        return key;
    }

    /** Creates a widget bound to this setting. Recreate after reset or undo. */
    public AbstractWidget createWidget(int x, int y, int width) {
        AbstractWidget widget = factory.create(this, x, y, width);
        widget.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
        widget.active = isAvailable();
        return widget;
    }

    /** Evaluates dependencies against the current live settings. */
    public boolean isAvailable() {
        return available.getAsBoolean();
    }

    /** Reports whether the live value differs from its default. */
    public boolean isModified() {
        return !Objects.equals(getter.get(), defaultValue);
    }

    /** Restores the default value. */
    public void reset() {
        setter.accept(defaultValue);
    }

    /** Restores the value present when this binding was created. */
    public void undo() {
        setter.accept(initialValue);
    }

    private Component message(Component value) {
        return Component.translatable("bvengomodcore.button.toggle", Component.translatable(key), value);
    }

    private interface WidgetFactory<T> {
        AbstractWidget create(ConfigOption<T> option, int x, int y, int width);
    }

    private static final class IntegerSlider extends AbstractSliderButton {
        private final ConfigOption<Integer> option;
        private final int minimum;
        private final int maximum;

        private IntegerSlider(ConfigOption<Integer> option, int x, int y, int width, int minimum, int maximum) {
            super(x, y, width, 20, Component.empty(),
                    (double) (option.getter.get() - minimum) / (maximum - minimum));
            this.option = option;
            this.minimum = minimum;
            this.maximum = maximum;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(option.message(Component.literal(Integer.toString(option.getter.get()))));
        }

        @Override
        protected void applyValue() {
            int selected = minimum + (int) Math.round(value * (maximum - minimum));
            option.setter.accept(selected);
            value = (double) (selected - minimum) / (maximum - minimum);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            boolean left = event.key() == InputConstants.KEY_LEFT;
            boolean right = event.key() == InputConstants.KEY_RIGHT;
            if (canChangeValue && (left || right)) {
                int step = left ? -1 : 1;
                int selected = Math.clamp(option.getter.get() + step, minimum, maximum);
                setValue((double) (selected - minimum) / (maximum - minimum));
                return true;
            }

            return super.keyPressed(event);
        }
    }
}
