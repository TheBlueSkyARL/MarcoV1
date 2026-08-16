package com.hongminh54.client.macro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MacroStorage {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path macroDirectory = FabricLoader.getInstance().getConfigDir().resolve("macrov1").resolve("macros");

    public void ensureDirectory() {
        try {
            Files.createDirectories(macroDirectory);
        } catch (IOException exception) {
            MacroStatus.error("Failed to create macro folder: " + exception.getMessage());
        }
    }

    public List<Macro> loadAll() {
        ensureDirectory();
        List<Macro> macros = new ArrayList<>();

        try (var stream = Files.list(macroDirectory)) {
            stream.filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(path -> load(path, macros));
        } catch (IOException exception) {
            MacroStatus.error("Failed to list macros: " + exception.getMessage());
        }

        return macros;
    }

    public void save(Macro macro) {
        ensureDirectory();
        macro.name = MacroNames.clean(macro.name);
        Path target = macroDirectory.resolve(macro.name + ".json");

        try (Writer writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            gson.toJson(macro, writer);
        } catch (IOException exception) {
            MacroStatus.error("Failed to save macro " + macro.name + ": " + exception.getMessage());
        }
    }

    public void delete(String macroName) {
        ensureDirectory();
        Path target = macroDirectory.resolve(MacroNames.clean(macroName) + ".json");
        try {
            Files.deleteIfExists(target);
        } catch (IOException exception) {
            MacroStatus.error("Failed to delete macro " + macroName + ": " + exception.getMessage());
        }
    }

    public Path getMacroDirectory() {
        return macroDirectory;
    }

    private void load(Path path, List<Macro> macros) {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            Macro macro = gson.fromJson(reader, Macro.class);
            if (macro != null) {
                normalize(macro);
                macros.add(macro);
            }
        } catch (Exception exception) {
            MacroStatus.error("Skipped invalid macro " + path.getFileName() + ": " + exception.getMessage());
        }
    }

    private void normalize(Macro macro) {
        macro.name = MacroNames.clean(macro.name);
        if (macro.actions == null) {
            macro.actions = new ArrayList<>();
        }
        if (macro.settings == null) {
            macro.settings = new MacroSettings();
        }
        if (macro.settings.serverAddress == null) {
            macro.settings.serverAddress = "";
        }
        if (macro.settings.defaultLoopCount == 0) {
            macro.settings.defaultLoopCount = 1;
        }
        macro.settings.defaultLoopDelayTicks = Math.max(0, macro.settings.defaultLoopDelayTicks);
        macro.settings.randomDelayMinTicks = Math.max(0, macro.settings.randomDelayMinTicks);
        macro.settings.randomDelayMaxTicks = Math.max(macro.settings.randomDelayMinTicks, macro.settings.randomDelayMaxTicks);
        macro.settings.minimumHealth = Math.max(0.0F, macro.settings.minimumHealth);

        List<MacroAction> normalized = new ArrayList<>(macro.actions.size());
        for (MacroAction action : macro.actions) {
            if (action == null) {
                continue;
            }
            if (action.type == null) {
                action.type = MacroActionType.WAIT;
            }
            if (action.value == null) {
                action.value = "";
            }
            action.ticks = Math.max(1, action.ticks);
            normalized.add(action);
        }
        macro.actions = normalized;
    }
}
