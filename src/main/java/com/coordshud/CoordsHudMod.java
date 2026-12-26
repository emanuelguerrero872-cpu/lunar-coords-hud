package com.coordshud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class CoordsHudMod implements ClientModInitializer {
    public static KeyBinding settingsKey;
    public static KeyBinding copyKey;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("coordshud", "main"));
        settingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.coordshud.settings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        copyKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.coordshud.copy", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        HudElementRegistry.addLast(Identifier.of("coordshud", "hud"),
                (context, tickCounter) -> HudRenderer.renderInGame(context));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (settingsKey.wasPressed()) {
                client.setScreen(new SettingsScreen());
            }
            while (copyKey.wasPressed()) {
                if (client.player == null) continue;
                var pos = client.player.getBlockPos();
                client.keyboard.setClipboard(pos.getX() + " " + pos.getY() + " " + pos.getZ());
                client.player.sendMessage(Text.literal("Coordinates copied"), true);
            }
        });
    }
}
