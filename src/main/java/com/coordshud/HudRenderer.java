package com.coordshud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HudRenderer {
    /** A piece of text at a position inside a box (unscaled). */
    private record Piece(String text, int color, int x, int y) {}

    /** A draggable box on screen. element is null for the grouped HUD. */
    public record Box(Config.Element element, int x, int y, int width, int height) {
        public boolean contains(double mx, double my) {
            return mx >= x && mx < x + width && my >= y && my < y + height;
        }
    }

    private static final String[] FACING = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    private static final String[] X_SIGN = {"", "-", "-", "-", "", "+", "+", "+"};
    private static final String[] Z_SIGN = {"+", "+", "", "-", "-", "-", "", "+"};
    private static final Pattern CHUNKS = Pattern.compile("C: (\\d+)");
    private static final int LINE = 10;
    private static final int PAD = 3;

    public static void renderInGame(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        Config config = Config.get();
        if (!config.enabled || client.player == null) return;
        if (client.getDebugHud().shouldShowDebugHud()) return;
        if (client.currentScreen instanceof HudEditScreen) return;
        if (client.currentScreen instanceof ChatScreen && !config.showWhileTyping) return;
        render(context);
    }

    /** Draws the HUD and returns the boxes it drew, for dragging. */
    public static List<Box> render(DrawContext context) {
        List<Box> boxes = new ArrayList<>();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return boxes;
        Config c = Config.get();
        TextRenderer font = client.textRenderer;

        int dir = Math.floorMod(Math.round(client.player.getYaw() / 45f), 8);
        List<Config.Element> elements = new ArrayList<>();
        List<String[]> texts = new ArrayList<>(); // {label, value}

        add(elements, texts, c.xCoord, "X: ", number(client.player.getX(), c.decimals));
        add(elements, texts, c.yCoord, "Y: ", number(client.player.getY(), c.decimals));
        add(elements, texts, c.zCoord, "Z: ", number(client.player.getZ(), c.decimals));

        // In the grouped vertical layout the direction sits in a column beside X, Y, Z.
        boolean sideDirection = c.direction.enabled && c.vertical && !c.moveIndividually
                && c.xCoord.enabled && c.yCoord.enabled && c.zCoord.enabled;
        if (!sideDirection) {
            String signs = (X_SIGN[dir].isEmpty() ? "" : " " + X_SIGN[dir] + "X")
                    + (Z_SIGN[dir].isEmpty() ? "" : " " + Z_SIGN[dir] + "Z");
            add(elements, texts, c.direction, "Facing: ", FACING[dir] + signs);
        }
        if (c.renderers.enabled) add(elements, texts, c.renderers, "C: ", chunkCount(client));
        if (c.biome.enabled) add(elements, texts, c.biome, "Biome: ", biomeName(client));

        if (elements.isEmpty()) return boxes;

        if (c.moveIndividually) {
            for (int i = 0; i < elements.size(); i++) {
                Config.Element e = elements.get(i);
                String[] t = texts.get(i);
                int labelWidth = font.getWidth(t[0]);
                List<Piece> pieces = List.of(
                        new Piece(t[0], e.labelColor, 0, 0),
                        new Piece(t[1], e.valueColor, labelWidth, 0));
                boxes.add(draw(context, e, e.x, e.y, pieces, labelWidth + font.getWidth(t[1]), LINE - 1));
            }
            return boxes;
        }

        List<Piece> pieces = new ArrayList<>();
        int cursor = 0;
        int width = 0;
        int coordWidth = 0;
        for (int i = 0; i < elements.size(); i++) {
            Config.Element e = elements.get(i);
            String[] t = texts.get(i);
            int labelWidth = font.getWidth(t[0]);
            int total = labelWidth + font.getWidth(t[1]);
            int px = c.vertical ? 0 : cursor;
            int py = c.vertical ? i * LINE : 0;
            pieces.add(new Piece(t[0], e.labelColor, px, py));
            pieces.add(new Piece(t[1], e.valueColor, px + labelWidth, py));
            if (c.vertical) width = Math.max(width, total);
            else width = cursor + total;
            if (i < 3) coordWidth = Math.max(coordWidth, total);
            cursor += total + 8;
        }
        if (sideDirection) {
            int column = Math.max(coordWidth + 20, 70);
            String[] side = {X_SIGN[dir], FACING[dir], Z_SIGN[dir]};
            for (int i = 0; i < 3; i++) {
                pieces.add(new Piece(side[i], c.direction.valueColor, column, i * LINE));
                width = Math.max(width, column + font.getWidth(side[i]));
            }
            width = Math.max(width, column + font.getWidth("NW"));
        }
        int height = c.vertical ? elements.size() * LINE - 1 : LINE - 1;
        boxes.add(draw(context, null, c.x, c.y, pieces, width, height));
        return boxes;
    }

    private static void add(List<Config.Element> elements, List<String[]> texts,
                            Config.Element e, String label, String value) {
        if (!e.enabled) return;
        elements.add(e);
        texts.add(new String[]{label, value});
    }

    private static Box draw(DrawContext context, Config.Element element, int x, int y,
                            List<Piece> pieces, int width, int height) {
        MinecraftClient client = MinecraftClient.getInstance();
        Config c = Config.get();
        int w = width + PAD * 2;
        int h = height + PAD * 2;
        int scaledW = MathHelper.ceil(w * c.scale);
        int scaledH = MathHelper.ceil(h * c.scale);
        // Keep the box on screen, e.g. after a window resize.
        int sx = MathHelper.clamp(x, 0, Math.max(0, context.getScaledWindowWidth() - scaledW));
        int sy = MathHelper.clamp(y, 0, Math.max(0, context.getScaledWindowHeight() - scaledH));

        context.getMatrices().pushMatrix();
        context.getMatrices().translate((float) sx, (float) sy);
        context.getMatrices().scale(c.scale, c.scale);
        if (c.showBackground) context.fill(0, 0, w, h, c.backgroundColor);
        if (c.showBorder) {
            context.fill(0, 0, w, 1, c.borderColor);
            context.fill(0, h - 1, w, h, c.borderColor);
            context.fill(0, 1, 1, h - 1, c.borderColor);
            context.fill(w - 1, 1, w, h - 1, c.borderColor);
        }
        for (Piece p : pieces) {
            context.drawText(client.textRenderer, p.text(), p.x() + PAD, p.y() + PAD, p.color(), c.textShadow);
        }
        context.getMatrices().popMatrix();
        return new Box(element, sx, sy, scaledW, scaledH);
    }

    private static String number(double value, int decimals) {
        if (decimals <= 0) return Integer.toString(MathHelper.floor(value));
        return String.format(Locale.ROOT, "%." + decimals + "f", value);
    }

    private static String chunkCount(MinecraftClient client) {
        String debug = client.worldRenderer.getChunksDebugString();
        if (debug == null) return "?";
        Matcher m = CHUNKS.matcher(debug);
        return m.find() ? m.group(1) : "?";
    }

    private static String biomeName(MinecraftClient client) {
        return client.world.getBiome(client.player.getBlockPos()).getKey()
                .map(key -> Text.translatable(key.getValue().toTranslationKey("biome")).getString())
                .orElse("Unknown");
    }
}
