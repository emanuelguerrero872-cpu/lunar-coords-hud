package com.coordshud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class SettingsScreen extends Screen {
    private static final int W = 150;
    private static final int H = 18;
    private static final int ROW = 20;
    private boolean waitingForKey;

    public SettingsScreen() {
        super(Text.literal("Coordinates"));
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int left = width / 2 - W - 4;
        int right = width / 2 + 4;
        int y = 18;

        addDrawableChild(new ValueSlider(left, y, W, H, (c.scale - 0.5) / 2.5,
                v -> String.format("Scale: %.2f", 0.5 + v * 2.5),
                v -> c.scale = (float) (0.5 + v * 2.5)));
        toggle(right, y, W, "HUD", () -> c.enabled, () -> c.enabled = !c.enabled);
        y += ROW;

        element(left, y, "X Coordinate", c.xCoord);
        element(right, y, "Y Coordinate", c.yCoord);
        y += ROW;
        element(left, y, "Z Coordinate", c.zCoord);
        element(right, y, "C (Renderers)", c.renderers);
        y += ROW;
        element(left, y, "Direction", c.direction);
        element(right, y, "Biome", c.biome);
        y += ROW;

        button(left, y, W, "List Mode: " + (c.vertical ? "Vertical" : "Horizontal"),
                () -> c.vertical = !c.vertical);
        toggle(right, y, W, "Text Shadow", () -> c.textShadow, () -> c.textShadow = !c.textShadow);
        y += ROW;
        toggle(left, y, W, "Show While Typing", () -> c.showWhileTyping,
                () -> c.showWhileTyping = !c.showWhileTyping);
        button(right, y, W, "Decimals: " + (c.decimals == 0 ? "OFF" : c.decimals),
                () -> c.decimals = (c.decimals + 1) % 4);
        y += ROW;
        toggle(left, y, W, "Background", () -> c.showBackground, () -> c.showBackground = !c.showBackground);
        color(right, y, W, "Background Color", () -> new ColorScreen(this, "Background Color",
                () -> c.backgroundColor, v -> c.backgroundColor = v));
        y += ROW;
        toggle(left, y, W, "Border", () -> c.showBorder, () -> c.showBorder = !c.showBorder);
        color(right, y, W, "Border Color", () -> new ColorScreen(this, "Border Color",
                () -> c.borderColor, v -> c.borderColor = v));
        y += ROW;
        toggle(left, y, W, "Move Individually", () -> c.moveIndividually,
                () -> c.moveIndividually = !c.moveIndividually);
        String keyName = waitingForKey ? "press a key..."
                : CoordsHudMod.copyKey.isUnbound() ? "NONE"
                : CoordsHudMod.copyKey.getBoundKeyLocalizedText().getString();
        button(right, y, W, "Copy Key: " + keyName, () -> waitingForKey = true);
        y += ROW;

        addDrawableChild(ButtonWidget.builder(Text.literal("Edit HUD Layout"),
                        b -> client.setScreen(new HudEditScreen(this)))
                .dimensions(left, y, W, H).build());
        button(right, y, 73, "Reset All", Config::reset);
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(right + 77, y, 73, H).build());
    }

    /** A button that changes a setting, saves, and rebuilds the screen. */
    private void button(int x, int y, int w, String text, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> {
            action.run();
            Config.save();
            clearAndInit();
        }).dimensions(x, y, w, H).build());
    }

    private void toggle(int x, int y, int w, String name, BooleanSupplier state, Runnable flip) {
        button(x, y, w, name + ": " + (state.getAsBoolean() ? "§aON" : "§cOFF"), flip);
    }

    private void color(int x, int y, int w, String text, java.util.function.Supplier<Screen> screen) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> client.setScreen(screen.get()))
                .dimensions(x, y, w, H).build());
    }

    /** ON/OFF button plus a small button for each of the two text colors. */
    private void element(int x, int y, String name, Config.Element e) {
        toggle(x, y, W - 40, name, () -> e.enabled, () -> e.enabled = !e.enabled);
        color(x + W - 38, y, 18, "L", () -> new ColorScreen(this, name + " label color",
                () -> e.labelColor, v -> e.labelColor = v));
        color(x + W - 18, y, 18, "V", () -> new ColorScreen(this, name + " value color",
                () -> e.valueColor, v -> e.valueColor = v));
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!waitingForKey) return super.keyPressed(input);
        // Escape clears the binding.
        CoordsHudMod.copyKey.setBoundKey(input.isEscape()
                ? InputUtil.UNKNOWN_KEY : InputUtil.fromKeyCode(input));
        KeyBinding.updateKeysByCode();
        client.options.write();
        waitingForKey = false;
        clearAndInit();
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 6, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(null);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
