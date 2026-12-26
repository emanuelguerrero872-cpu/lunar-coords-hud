package com.coordshud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class Element {
        public boolean enabled = true;
        public int labelColor = 0xFFFFFFFF;
        public int valueColor = 0xFFFFFFFF;
        public int x = 5;
        public int y = 5;

        public Element() {}

        Element(boolean enabled, int valueColor, int y) {
            this.enabled = enabled;
            this.valueColor = valueColor;
            this.y = y;
        }
    }

    public boolean enabled = true;
    public float scale = 1.0f;
    public int x = 5;
    public int y = 5;

    public Element xCoord = new Element(true, 0xFFFFFFFF, 5);
    public Element yCoord = new Element(true, 0xFFFFFFFF, 20);
    public Element zCoord = new Element(true, 0xFFFFFFFF, 35);
    public Element renderers = new Element(false, 0xFFFFFFFF, 50);
    public Element direction = new Element(true, 0xFFFFFFFF, 65);
    public Element biome = new Element(true, 0xFF55FF55, 80);

    public boolean vertical = true;
    public boolean textShadow = true;
    public boolean showWhileTyping = true;
    public boolean showBackground = false;
    public boolean showBorder = false;
    public boolean moveIndividually = false;
    public int decimals = 0;
    public int backgroundColor = 0x6F000000;
    public int borderColor = 0x9F000000;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("coordshud.json");
    }

    public static Config get() {
        if (instance == null) {
            try {
                if (Files.exists(file())) instance = GSON.fromJson(Files.readString(file()), Config.class);
            } catch (Exception e) {
                System.err.println("[CoordsHUD] Could not read config: " + e);
            }
            if (instance == null) instance = new Config();
        }
        return instance;
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(get()));
        } catch (IOException e) {
            System.err.println("[CoordsHUD] Could not save config: " + e);
        }
    }

    public static void reset() {
        instance = new Config();
        save();
    }
}
