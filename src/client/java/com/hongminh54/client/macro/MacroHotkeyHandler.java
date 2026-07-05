package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.util.HashMap;
import java.util.Map;

public class MacroHotkeyHandler {
    private final Map<String, Boolean> previousStates = new HashMap<>();

    public void tick(MacroManager manager) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) {
            previousStates.clear();
            return;
        }

        long handle = client.getWindow().getHandle();
        for (Macro macro : manager.getMacros()) {
            if (macro.settings == null || macro.settings.hotkeyCode < 0) {
                continue;
            }

            boolean pressed = InputUtil.isKeyPressed(handle, macro.settings.hotkeyCode);
            boolean wasPressed = previousStates.getOrDefault(macro.name, false);
            previousStates.put(macro.name, pressed);
            if (pressed && !wasPressed) {
                manager.play(macro.name, 0, -1);
            }
        }
    }
}
