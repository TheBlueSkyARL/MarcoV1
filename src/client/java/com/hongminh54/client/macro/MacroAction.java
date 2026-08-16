package com.hongminh54.client.macro;

import net.minecraft.text.Text;

public class MacroAction {
    public MacroActionType type = MacroActionType.WAIT;
    public String value = "";
    public int ticks = 1;

    public MacroAction() {
    }

    public MacroAction(MacroActionType type, String value, int ticks) {
        this.type = type;
        this.value = value;
        this.ticks = Math.max(1, ticks);
    }

    public static MacroAction waitTicks(int ticks) {
        return new MacroAction(MacroActionType.WAIT, "", ticks);
    }

    public static MacroAction chat(String message) {
        return new MacroAction(MacroActionType.CHAT, message, 1);
    }

    public static MacroAction command(String command) {
        return new MacroAction(MacroActionType.COMMAND, command.startsWith("/") ? command.substring(1) : command, 1);
    }

    public static MacroAction key(String keyName, int ticks) {
        return new MacroAction(MacroActionType.KEY, keyName.toLowerCase(), ticks);
    }

    public static MacroAction keyDown(String keyName) {
        return new MacroAction(MacroActionType.KEY_DOWN, keyName.toLowerCase(), 1);
    }

    public static MacroAction keyUp(String keyName) {
        return new MacroAction(MacroActionType.KEY_UP, keyName.toLowerCase(), 1);
    }

    public MacroAction copy() {
        return new MacroAction(type, value, ticks);
    }

    public String displayText() {
        return switch (type) {
            case WAIT -> Text.translatable("macrov1.action.wait", ticks).getString();
            case CHAT -> Text.translatable("macrov1.action.chat", value).getString();
            case COMMAND -> Text.translatable("macrov1.action.command", value).getString();
            case KEY -> Text.translatable("macrov1.action.key", value, ticks).getString();
            case KEY_DOWN -> Text.translatable("macrov1.action.key_down", value).getString();
            case KEY_UP -> Text.translatable("macrov1.action.key_up", value).getString();
        };
    }
}
