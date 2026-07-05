package com.hongminh54.client.macro;

public final class MacroClientBridge {
    private static final MacroManager MANAGER = new MacroManager();

    private MacroClientBridge() {
    }

    public static MacroManager manager() {
        return MANAGER;
    }

    public static void recordChat(String message) {
        MANAGER.recordChat(message);
    }

    public static void recordCommand(String command) {
        if (!command.startsWith("macro")) {
            MANAGER.recordCommand(command);
        }
    }
}
