package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;

import java.util.HashMap;
import java.util.Map;

public class MacroRecorder {
    private final MinecraftClient client = MinecraftClient.getInstance();
    private final Map<String, Boolean> keyStates = new HashMap<>();
    private Macro macro;
    private int ticksSinceLastAction;

    public void start(String name) {
        macro = new Macro(name);
        ticksSinceLastAction = 0;
        resetKeyStates();
        MacroStatus.info("Recording macro '" + macro.name + "'.");
    }

    public Macro stop() {
        if (macro == null) {
            MacroStatus.error("No active recording.");
            return null;
        }

        flushPressedKeys();
        Macro finished = macro;
        macro = null;
        ticksSinceLastAction = 0;
        keyStates.clear();
        MacroStatus.info("Recorded " + finished.actions.size() + " actions in '" + finished.name + "'.");
        return finished;
    }

    public boolean isRecording() {
        return macro != null;
    }

    public void tick() {
        if (macro != null) {
            if (client.player == null || client.world == null || client.currentScreen != null) {
                flushPressedKeys();
                ticksSinceLastAction++;
                return;
            }
            recordKeyTransitions();
            ticksSinceLastAction++;
        }
    }

    public void recordChat(String message) {
        addTimedAction(MacroAction.chat(message));
    }

    public void recordCommand(String command) {
        addTimedAction(MacroAction.command(command));
    }

    public Macro getMacro() {
        return macro;
    }

    private void addTimedAction(MacroAction action) {
        if (macro == null) {
            return;
        }

        if (ticksSinceLastAction > 0) {
            macro.actions.add(MacroAction.waitTicks(ticksSinceLastAction));
        }
        macro.actions.add(action);
        ticksSinceLastAction = 0;
    }

    private void resetKeyStates() {
        keyStates.clear();
        KeyActionResolver.supportedKeys().forEach((name, keyBinding) -> keyStates.put(name, keyBinding.isPressed()));
    }

    private void recordKeyTransitions() {
        if (client.player == null || client.world == null || client.currentScreen != null) {
            return;
        }

        KeyActionResolver.supportedKeys().forEach((name, keyBinding) -> {
            boolean wasPressed = keyStates.getOrDefault(name, false);
            boolean isPressed = keyBinding.isPressed();
            if (wasPressed == isPressed) {
                return;
            }

            keyStates.put(name, isPressed);
            addTimedAction(isPressed ? MacroAction.keyDown(name) : MacroAction.keyUp(name));
        });
    }

    private void flushPressedKeys() {
        keyStates.forEach((name, pressed) -> {
            if (pressed) {
                addTimedAction(MacroAction.keyUp(name));
                keyStates.put(name, false);
            }
        });
    }
}
