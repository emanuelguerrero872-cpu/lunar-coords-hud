package com.coordshud;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

public class ValueSlider extends SliderWidget {
    private final DoubleConsumer setter;
    private final DoubleFunction<String> label;

    public ValueSlider(int x, int y, int width, int height, double start,
                       DoubleFunction<String> label, DoubleConsumer setter) {
        super(x, y, width, height, Text.literal(label.apply(start)), start);
        this.label = label;
        this.setter = setter;
    }

    @Override
    protected void updateMessage() {
        setMessage(Text.literal(label.apply(value)));
    }

    @Override
    protected void applyValue() {
        setter.accept(value);
    }
}
