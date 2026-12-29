package com.example.cleanbright;

import com.example.cleanbright.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class CleanBrightClient implements ClientModInitializer {
    public static final String MOD_ID = "cleanbright";

    private static ModConfig config = new ModConfig();

    public static boolean isEnabled() {
        return config.enabled;
    }

    @Override
    public void onInitializeClient() {
        config = ModConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cleanbright.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                toggle(client);
            }
        });
    }

    private static void toggle(MinecraftClient client) {
        config.enabled = !config.enabled;
        config.save();

        if (client.player != null) {
            String key = config.enabled ? "message.cleanbright.on" : "message.cleanbright.off";
            Formatting color = config.enabled ? Formatting.GREEN : Formatting.GRAY;
            client.player.sendMessage(Text.translatable(key).formatted(color), true);
        }
    }
}
