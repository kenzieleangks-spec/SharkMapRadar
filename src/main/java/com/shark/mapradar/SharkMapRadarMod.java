package com.shark.mapradar;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SharkMapRadarMod implements ClientModInitializer {
    public static KeyBinding openMapKey;

    @Override
    public void onInitializeClient() {
        WaypointManager.INSTANCE.init();
        MinimapRenderer.register();

        openMapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.sharkmapradar.map",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "category.sharkmapradar"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMapKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new FullMapScreen());
                }
            }
        });

        System.out.println("[SharkMapRadar] Loaded!");
    }
}
