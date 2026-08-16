package com.hongminh54.client.macro;

import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MacroHotkeys {
    private MacroHotkeys() {
    }

    public static String displayName(int code) {
        if (code <= 0) {
            return "None";
        }

        return InputUtil.fromKeyCode(new KeyInput(code, 0, 0)).getLocalizedText().getString();
    }

    public static int fromName(String name) {
        if (name == null) {
            return -1;
        }

        return switch (name.trim().toUpperCase()) {
            case "F1" -> GLFW.GLFW_KEY_F1;
            case "F2" -> GLFW.GLFW_KEY_F2;
            case "F3" -> GLFW.GLFW_KEY_F3;
            case "F4" -> GLFW.GLFW_KEY_F4;
            case "F5" -> GLFW.GLFW_KEY_F5;
            case "F6" -> GLFW.GLFW_KEY_F6;
            case "F7" -> GLFW.GLFW_KEY_F7;
            case "F8" -> GLFW.GLFW_KEY_F8;
            case "F9" -> GLFW.GLFW_KEY_F9;
            case "F10" -> GLFW.GLFW_KEY_F10;
            case "F11" -> GLFW.GLFW_KEY_F11;
            case "F12" -> GLFW.GLFW_KEY_F12;
            case "NONE", "CLEAR" -> -1;
            default -> -1;
        };
    }
}
