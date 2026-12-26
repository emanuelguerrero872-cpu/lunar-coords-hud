package com.coordshud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class ColorScreen extends Screen {
    private final Screen parent;
    private final IntSupplier getter;
    private final IntConsumer setter;

    public ColorScreen(Screen parent, String title, IntSupplier getter, IntConsumer setter) {
        super(Text.literal(title));
        this.parent = parent;
        this.getter = getter;
        this.setter = setter;
    }

    @Override
    protected void init() {
        String[] names = {"Red", "Green", "Blue", "Opacity"};
        int[] shifts = {16, 8, 0, 24};
        for (int i = 0; i < 4; i++) {
            String name = names[i];
            int shift = shifts[i];
            double start = ((getter.getAsInt() >>> shift) & 0xFF) / 255.0;
            addDrawableChild(new ValueSlider(width / 2 - 100, 50 + i * 24, 200, 20, start,
                    v -> name + ": " + Math.round(v * 255),
                    v -> setter.accept((getter.getAsInt() & ~(0xFF << shift))
                            | ((int) Math.round(v * 255) << shift))));
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 50, 180, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                String.format("#%08X", getter.getAsInt()), width / 2, 34, 0xFFAAAAAA);
        context.fill(width / 2 - 101, 149, width / 2 + 101, 171, 0xFFFFFFFF);
        context.fill(width / 2 - 100, 150, width / 2 + 100, 170, getter.getAsInt());
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
