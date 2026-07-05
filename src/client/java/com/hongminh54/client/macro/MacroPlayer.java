package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class MacroPlayer {
    private final MinecraftClient client = MinecraftClient.getInstance();
    private final Random random = new Random();
    private final Set<KeyBinding> pressedKeys = new HashSet<>();
    private Macro macro;
    private int actionIndex;
    private int remainingTicks;
    private int cooldownTicks;
    private int completedLoops;
    private int loopCount = 1;
    private int loopDelayTicks;
    private int loopDelayRemaining;
    private KeyBinding activeKey;
    private boolean paused;

    public void play(Macro macro, int loopCount, int loopDelayTicks) {
        if (macro == null || macro.actions.isEmpty()) {
            MacroStatus.error("No actions to play.");
            return;
        }

        ensureSettings(macro);
        if (!canPlayOnCurrentServer(macro)) {
            MacroStatus.error("This macro is bound to server '" + macro.settings.serverAddress + "'.");
            return;
        }

        stop();
        this.macro = macro;
        this.loopCount = loopCount == 0 ? macro.settings.defaultLoopCount : loopCount;
        this.loopDelayTicks = loopDelayTicks < 0 ? macro.settings.defaultLoopDelayTicks : loopDelayTicks;
        this.actionIndex = 0;
        this.remainingTicks = 0;
        this.cooldownTicks = 0;
        this.completedLoops = 0;
        this.loopDelayRemaining = 0;
        this.paused = false;
        MacroStatus.info("Playing macro '" + macro.name + "'.");
    }

    public void stop() {
        releaseActiveKey();
        releasePressedKeys();
        if (macro != null) {
            MacroStatus.info("Stopped playback.");
        }
        macro = null;
        actionIndex = 0;
        remainingTicks = 0;
        cooldownTicks = 0;
        loopDelayRemaining = 0;
        paused = false;
    }

    public boolean isPlaying() {
        return macro != null;
    }

    public boolean isPaused() {
        return paused;
    }

    public void togglePause() {
        if (macro == null) {
            MacroStatus.error("No active playback.");
            return;
        }

        paused = !paused;
        if (paused) {
            suspendPressedKeys();
        } else {
            resumePressedKeys();
        }
        MacroStatus.info(paused ? "Paused playback." : "Resumed playback.");
    }

    public void tick() {
        if (macro == null) {
            return;
        }

        if (client.player == null || client.world == null) {
            stop();
            return;
        }

        if (shouldStopForSafety()) {
            stop();
            return;
        }

        if (paused) {
            return;
        }

        if (loopDelayRemaining > 0) {
            loopDelayRemaining--;
            return;
        }

        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }

        if (remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks == 0) {
                releaseActiveKey();
                actionIndex++;
                startRandomCooldown();
            }
            return;
        }

        if (actionIndex >= macro.actions.size()) {
            completedLoops++;
            if (loopCount > 0 && completedLoops >= loopCount) {
                stop();
                return;
            }
            actionIndex = 0;
            loopDelayRemaining = loopDelayTicks;
            return;
        }

        runAction(macro.actions.get(actionIndex));
    }

    private void runAction(MacroAction action) {
        if (action == null || action.type == null) {
            actionIndex++;
            return;
        }

        switch (action.type) {
            case WAIT -> {
                remainingTicks = Math.max(1, action.ticks);
            }
            case CHAT -> {
                client.player.networkHandler.sendChatMessage(action.value);
                finishInstantAction();
            }
            case COMMAND -> {
                client.player.networkHandler.sendChatCommand(action.value.startsWith("/") ? action.value.substring(1) : action.value);
                finishInstantAction();
            }
            case KEY -> {
                activeKey = KeyActionResolver.resolve(action.value);
                if (activeKey == null) {
                    MacroStatus.error("Unknown key action: " + action.value);
                    finishInstantAction();
                    return;
                }
                activeKey.setPressed(true);
                remainingTicks = Math.max(1, action.ticks);
            }
            case KEY_DOWN -> {
                KeyBinding key = KeyActionResolver.resolve(action.value);
                if (key == null) {
                    MacroStatus.error("Unknown key action: " + action.value);
                    finishInstantAction();
                    return;
                }
                key.setPressed(true);
                pressedKeys.add(key);
                finishInstantAction();
            }
            case KEY_UP -> {
                KeyBinding key = KeyActionResolver.resolve(action.value);
                if (key != null) {
                    key.setPressed(false);
                    pressedKeys.remove(key);
                }
                finishInstantAction();
            }
        }
    }

    private void finishInstantAction() {
        actionIndex++;
        startRandomCooldown();
    }

    private void startRandomCooldown() {
        if (macro == null || macro.settings.randomDelayMaxTicks <= 0) {
            return;
        }

        int min = Math.max(0, macro.settings.randomDelayMinTicks);
        int max = Math.max(min, macro.settings.randomDelayMaxTicks);
        cooldownTicks = min + random.nextInt(max - min + 1);
    }

    private void releaseActiveKey() {
        if (activeKey != null) {
            activeKey.setPressed(false);
            activeKey = null;
        }
    }

    private void releasePressedKeys() {
        for (KeyBinding key : pressedKeys) {
            key.setPressed(false);
        }
        pressedKeys.clear();
    }

    private boolean shouldStopForSafety() {
        if (macro.settings.stopOnDeath && !client.player.isAlive()) {
            MacroStatus.error("Playback stopped because the player died.");
            return true;
        }

        if (macro.settings.minimumHealth > 0.0F && client.player.getHealth() <= macro.settings.minimumHealth) {
            MacroStatus.error("Playback stopped because health is too low.");
            return true;
        }

        return macro.settings.stopWhenScreenOpen && client.currentScreen != null && !(client.currentScreen instanceof MacroScreen);
    }

    private boolean canPlayOnCurrentServer(Macro macro) {
        if (macro.settings.serverAddress == null || macro.settings.serverAddress.isBlank()) {
            return true;
        }

        if (client.getCurrentServerEntry() == null) {
            return false;
        }

        return macro.settings.serverAddress.equalsIgnoreCase(client.getCurrentServerEntry().address);
    }

    private void ensureSettings(Macro macro) {
        if (macro.settings == null) {
            macro.settings = new MacroSettings();
        }
    }

    private void suspendPressedKeys() {
        if (activeKey != null) {
            activeKey.setPressed(false);
        }
        for (KeyBinding key : pressedKeys) {
            key.setPressed(false);
        }
    }

    private void resumePressedKeys() {
        if (activeKey != null) {
            activeKey.setPressed(true);
        }
        for (KeyBinding key : pressedKeys) {
            key.setPressed(true);
        }
    }
}
