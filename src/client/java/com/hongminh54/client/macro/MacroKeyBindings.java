package com.hongminh54.client.macro;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class MacroKeyBindings {
    private static final KeyBinding.Category CATEGORY = new KeyBinding.Category(Identifier.of("macrov1", "main"));
    private static final MacroHotkeyHandler MACRO_HOTKEY_HANDLER = new MacroHotkeyHandler();
    private static KeyBinding playKey;
    private static KeyBinding recordKey;
    private static KeyBinding stopKey;
    private static KeyBinding openScreenKey;
    private static KeyBinding pauseKey;

    private MacroKeyBindings() {
    }

    public static void register() {
        openScreenKey = register("key.macrov1.open_screen", GLFW.GLFW_KEY_F7);
        playKey = register("key.macrov1.play", GLFW.GLFW_KEY_F8);
        recordKey = register("key.macrov1.record", GLFW.GLFW_KEY_F9);
        stopKey = register("key.macrov1.stop", GLFW.GLFW_KEY_F10);
        pauseKey = register("key.macrov1.pause", GLFW.GLFW_KEY_F11);
    }

    public static void tick(MacroManager manager) {
        while (openScreenKey.wasPressed()) {
            net.minecraft.client.MinecraftClient.getInstance().setScreen(new MacroScreen(manager));
        }

        while (playKey.wasPressed()) {
            manager.playSelected(0, -1);
        }

        while (recordKey.wasPressed()) {
            if (manager.isRecording()) {
                manager.stopRecordingAndSave();
            } else {
                manager.startRecording(manager.getSelectedMacro());
            }
        }

        while (stopKey.wasPressed()) {
            if (manager.isRecording()) {
                manager.stopRecordingAndSave();
            }
            if (manager.isPlaying()) {
                manager.stopPlayback();
            }
        }

        while (pauseKey.wasPressed()) {
            manager.togglePausePlayback();
        }

        MACRO_HOTKEY_HANDLER.tick(manager);
    }

    private static KeyBinding register(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                keyCode,
                CATEGORY
        ));
    }
}
