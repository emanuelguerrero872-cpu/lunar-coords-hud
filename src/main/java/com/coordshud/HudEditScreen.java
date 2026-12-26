package com.coordshud;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class HudEditScreen extends Screen {
    private final Screen parent;
    private List<HudRenderer.Box> boxes = new ArrayList<>();
    private HudRenderer.Box dragging;
    private double grabX;
    private double grabY;

    public HudEditScreen(Screen parent) {
        super(Text.literal("Edit HUD layout"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build());
    }

    // No blur or dimming, so the HUD is easy to place.
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        boxes = HudRenderer.render(context);
        for (HudRenderer.Box b : boxes) {
            context.drawStrokedRectangle(b.x(), b.y(), b.width(), b.height(), 0xFFFFFFFF);
        }
        context.drawCenteredTextWithShadow(textRenderer, "Drag to move. Scroll to resize.",
                width / 2, height - 42, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        for (HudRenderer.Box b : boxes) {
            if (b.contains(click.x(), click.y())) {
                dragging = b;
                grabX = click.x() - b.x();
                grabY = click.y() - b.y();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging == null) return super.mouseDragged(click, offsetX, offsetY);
        int x = (int) Math.max(0, Math.min(click.x() - grabX, width - dragging.width()));
        int y = (int) Math.max(0, Math.min(click.y() - grabY, height - dragging.height()));
        if (dragging.element() == null) {
            Config.get().x = x;
            Config.get().y = y;
        } else {
            dragging.element().x = x;
            dragging.element().y = y;
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        Config.save();
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        Config c = Config.get();
        c.scale = (float) Math.max(0.5, Math.min(3.0, c.scale + vertical * 0.05));
        return true;
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
