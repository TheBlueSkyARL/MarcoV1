package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class MacroStatus {
    private MacroStatus() {
    }

    public static void info(String message) {
        send("[MacroV1] " + message);
    }

    public static void error(String message) {
        send("[MacroV1] Error: " + message);
    }

    private static void send(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.inGameHud != null) {
            client.inGameHud.getChatHud().addMessage(Text.literal(message));
        }
    }
}
