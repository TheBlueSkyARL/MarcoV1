package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class MacroManager {
    private final MacroStorage storage = new MacroStorage();
    private final MacroRecorder recorder = new MacroRecorder();
    private final MacroPlayer player = new MacroPlayer();
    private final Map<String, Macro> macros = new LinkedHashMap<>();
    private String selectedMacro = "default";

    public void initialize() {
        reload();
        if (!macros.containsKey("default")) {
            Macro macro = new Macro("default");
            macro.actions.add(MacroAction.command("help"));
            macros.put(macro.name, macro);
            storage.save(macro);
        }
    }

    public void reload() {
        macros.clear();
        for (Macro macro : storage.loadAll()) {
            macros.put(macro.name, macro);
        }
    }

    public void tick() {
        recorder.tick();
        player.tick();
    }

    public void startRecording(String name) {
        if (player.isPlaying()) {
            player.stop();
        }
        recorder.start(name);
        selectedMacro = MacroNames.clean(name);
    }

    public void stopRecordingAndSave() {
        Macro macro = recorder.stop();
        if (macro != null) {
            macros.put(macro.name, macro);
            selectedMacro = macro.name;
            storage.save(macro);
        }
    }

    public void playSelected(int loopCount, int loopDelayTicks) {
        if (recorder.isRecording()) {
            recorder.stop();
        }
        player.play(macros.get(selectedMacro), loopCount, loopDelayTicks);
    }

    public void play(String name, int loopCount, int loopDelayTicks) {
        selectedMacro = MacroNames.clean(name);
        playSelected(loopCount, loopDelayTicks);
    }

    public void stopPlayback() {
        player.stop();
    }

    public void togglePausePlayback() {
        player.togglePause();
    }

    public void select(String name) {
        String cleaned = MacroNames.clean(name);
        if (!macros.containsKey(cleaned)) {
            MacroStatus.error("Macro not found: " + cleaned);
            return;
        }
        selectedMacro = cleaned;
        MacroStatus.info("Selected macro '" + selectedMacro + "'.");
    }

    public void addAction(MacroAction action) {
        Macro macro = macros.computeIfAbsent(selectedMacro, Macro::new);
        ensureSettings(macro);
        macro.actions.add(action);
        storage.save(macro);
        MacroStatus.info("Added " + action.type.name().toLowerCase() + " action to '" + macro.name + "'.");
    }

    public void insertAction(int index, MacroAction action) {
        Macro macro = selectedOrCreate();
        int target = Math.max(0, Math.min(index, macro.actions.size()));
        macro.actions.add(target, action);
        storage.save(macro);
    }

    public void updateAction(int index, MacroAction action) {
        Macro macro = selectedOrCreate();
        if (!isActionIndexValid(macro, index)) {
            MacroStatus.error("Action index out of range.");
            return;
        }

        macro.actions.set(index, action);
        storage.save(macro);
    }

    public void duplicateAction(int index) {
        Macro macro = selectedOrCreate();
        if (!isActionIndexValid(macro, index)) {
            MacroStatus.error("Action index out of range.");
            return;
        }

        macro.actions.add(index + 1, macro.actions.get(index).copy());
        storage.save(macro);
    }

    public void deleteAction(int index) {
        Macro macro = selectedOrCreate();
        if (!isActionIndexValid(macro, index)) {
            MacroStatus.error("Action index out of range.");
            return;
        }

        macro.actions.remove(index);
        storage.save(macro);
    }

    public void moveAction(int index, int direction) {
        Macro macro = selectedOrCreate();
        int target = index + direction;
        if (!isActionIndexValid(macro, index) || !isActionIndexValid(macro, target)) {
            return;
        }

        Collections.swap(macro.actions, index, target);
        storage.save(macro);
    }

    public void clearSelected() {
        Macro macro = macros.computeIfAbsent(selectedMacro, Macro::new);
        ensureSettings(macro);
        macro.actions.clear();
        storage.save(macro);
        MacroStatus.info("Cleared macro '" + macro.name + "'.");
    }

    public boolean createMacro(String name, MacroSettings settings, MacroAction firstAction) {
        String cleaned = MacroNames.clean(name);
        if (macros.containsKey(cleaned)) {
            MacroStatus.error("Macro already exists: " + cleaned);
            return false;
        }

        Macro macro = new Macro(cleaned);
        macro.settings = settings == null ? new MacroSettings() : settings;
        normalizeSettings(macro.settings);
        if (firstAction != null) {
            macro.actions.add(firstAction);
        }

        macros.put(macro.name, macro);
        selectedMacro = macro.name;
        storage.save(macro);
        MacroStatus.info("Created macro '" + macro.name + "'.");
        return true;
    }

    public void renameSelected(String newName) {
        String oldName = selectedMacro;
        String cleaned = MacroNames.clean(newName);
        if (macros.containsKey(cleaned)) {
            MacroStatus.error("Macro already exists: " + cleaned);
            return;
        }

        Macro macro = selectedOrCreate();
        macros.remove(oldName);
        storage.delete(oldName);
        macro.name = cleaned;
        macros.put(cleaned, macro);
        selectedMacro = cleaned;
        storage.save(macro);
        MacroStatus.info("Renamed macro '" + oldName + "' to '" + cleaned + "'.");
    }

    public void deleteSelected() {
        String deleted = selectedMacro;
        macros.remove(deleted);
        storage.delete(deleted);
        selectedMacro = macros.keySet().stream().findFirst().orElse("default");
        if (macros.isEmpty()) {
            Macro macro = new Macro(selectedMacro);
            macros.put(macro.name, macro);
            storage.save(macro);
        }
        MacroStatus.info("Deleted macro '" + deleted + "'.");
    }

    public void duplicateSelected() {
        Macro source = selectedOrCreate();
        String baseName = source.name + "_copy";
        String name = baseName;
        int suffix = 2;
        while (macros.containsKey(name)) {
            name = baseName + "_" + suffix++;
        }

        Macro copy = new Macro(name);
        copy.description = source.description;
        copy.settings = copySettings(source.settings);
        for (MacroAction action : source.actions) {
            copy.actions.add(action.copy());
        }

        macros.put(copy.name, copy);
        selectedMacro = copy.name;
        storage.save(copy);
        MacroStatus.info("Duplicated macro as '" + copy.name + "'.");
    }

    public void setDefaultLoop(int loopCount, int delayTicks) {
        Macro macro = selectedOrCreate();
        macro.settings.defaultLoopCount = loopCount == 0 ? 1 : loopCount;
        macro.settings.defaultLoopDelayTicks = Math.max(0, delayTicks);
        storage.save(macro);
        MacroStatus.info("Updated default loop for '" + macro.name + "'.");
    }

    public void setRandomDelay(int minTicks, int maxTicks) {
        Macro macro = selectedOrCreate();
        macro.settings.randomDelayMinTicks = Math.max(0, minTicks);
        macro.settings.randomDelayMaxTicks = Math.max(macro.settings.randomDelayMinTicks, maxTicks);
        storage.save(macro);
        MacroStatus.info("Updated random delay for '" + macro.name + "'.");
    }

    public void setStopOnDeath(boolean enabled) {
        Macro macro = selectedOrCreate();
        macro.settings.stopOnDeath = enabled;
        storage.save(macro);
        MacroStatus.info("Stop on death is now " + enabled + ".");
    }

    public void setStopWhenScreenOpen(boolean enabled) {
        Macro macro = selectedOrCreate();
        macro.settings.stopWhenScreenOpen = enabled;
        storage.save(macro);
        MacroStatus.info("Stop when screen opens is now " + enabled + ".");
    }

    public void setMinimumHealth(float health) {
        Macro macro = selectedOrCreate();
        macro.settings.minimumHealth = Math.max(0.0F, health);
        storage.save(macro);
        MacroStatus.info("Minimum health is now " + macro.settings.minimumHealth + ".");
    }

    public void bindServer(String address) {
        Macro macro = selectedOrCreate();
        macro.settings.serverAddress = address == null ? "" : address.trim();
        storage.save(macro);
        MacroStatus.info(macro.settings.serverAddress.isBlank()
                ? "Cleared server binding for '" + macro.name + "'."
                : "Bound '" + macro.name + "' to " + macro.settings.serverAddress + ".");
    }

    public void setHotkeyCode(int hotkeyCode) {
        Macro macro = selectedOrCreate();
        macro.settings.hotkeyCode = hotkeyCode;
        storage.save(macro);
        MacroStatus.info("Updated hotkey for '" + macro.name + "'.");
    }

    public void bindCurrentServer() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getCurrentServerEntry() == null) {
            MacroStatus.error("No multiplayer server is active.");
            return;
        }

        bindServer(client.getCurrentServerEntry().address);
    }

    public void showSettings() {
        Macro macro = selectedOrCreate();
        MacroSettings settings = macro.settings;
        MacroStatus.info("Settings for '" + macro.name + "': loop=" + loopText(settings.defaultLoopCount)
                + ", loopDelay=" + settings.defaultLoopDelayTicks
                + ", randomDelay=" + settings.randomDelayMinTicks + "-" + settings.randomDelayMaxTicks
                + ", stopOnDeath=" + settings.stopOnDeath
                + ", stopWhenScreenOpen=" + settings.stopWhenScreenOpen
                + ", minimumHealth=" + settings.minimumHealth
                + ", hotkey=" + MacroHotkeys.displayName(settings.hotkeyCode)
                + ", server=" + (settings.serverAddress == null || settings.serverAddress.isBlank() ? "any" : settings.serverAddress));
    }

    public void recordChat(String message) {
        if (recorder.isRecording() && !player.isPlaying()) {
            recorder.recordChat(message);
        }
    }

    public void recordCommand(String command) {
        if (recorder.isRecording() && !player.isPlaying()) {
            recorder.recordCommand(command);
        }
    }

    public Collection<Macro> getMacros() {
        return macros.values();
    }

    public String getSelectedMacro() {
        return selectedMacro;
    }

    public boolean isRecording() {
        return recorder.isRecording();
    }

    public boolean isPlaying() {
        return player.isPlaying();
    }

    public boolean isPaused() {
        return player.isPaused();
    }

    public MacroStorage getStorage() {
        return storage;
    }

    public Macro getSelectedMacroObject() {
        return selectedOrCreate();
    }

    private Macro selectedOrCreate() {
        Macro macro = macros.computeIfAbsent(selectedMacro, Macro::new);
        ensureSettings(macro);
        return macro;
    }

    private void ensureSettings(Macro macro) {
        if (macro.settings == null) {
            macro.settings = new MacroSettings();
        }
        normalizeSettings(macro.settings);
    }

    private void normalizeSettings(MacroSettings settings) {
        settings.defaultLoopCount = settings.defaultLoopCount == 0 ? 1 : settings.defaultLoopCount;
        settings.defaultLoopDelayTicks = Math.max(0, settings.defaultLoopDelayTicks);
        settings.randomDelayMinTicks = Math.max(0, settings.randomDelayMinTicks);
        settings.randomDelayMaxTicks = Math.max(settings.randomDelayMinTicks, settings.randomDelayMaxTicks);
        settings.minimumHealth = Math.max(0.0F, settings.minimumHealth);
        if (settings.serverAddress == null) {
            settings.serverAddress = "";
        }
    }

    private boolean isActionIndexValid(Macro macro, int index) {
        return index >= 0 && index < macro.actions.size();
    }

    public String loopText(int loopCount) {
        return loopCount < 0 ? "Infinite" : Integer.toString(loopCount);
    }

    private MacroSettings copySettings(MacroSettings source) {
        MacroSettings copy = new MacroSettings();
        if (source == null) {
            return copy;
        }

        copy.defaultLoopCount = source.defaultLoopCount;
        copy.defaultLoopDelayTicks = source.defaultLoopDelayTicks;
        copy.randomDelayMinTicks = source.randomDelayMinTicks;
        copy.randomDelayMaxTicks = source.randomDelayMaxTicks;
        copy.stopOnDeath = source.stopOnDeath;
        copy.stopWhenScreenOpen = source.stopWhenScreenOpen;
        copy.minimumHealth = source.minimumHealth;
        copy.serverAddress = source.serverAddress;
        copy.hotkeyCode = source.hotkeyCode;
        normalizeSettings(copy);
        return copy;
    }
}
