package com.hongminh54.client.macro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class MacroScreen extends Screen {
    private final MacroManager manager;
    private int selectedIndex;
    private ButtonWidget playButton;
    private ButtonWidget recordButton;
    private ButtonWidget stopButton;
    private ButtonWidget pauseButton;
    private ButtonWidget clearButton;
    private ButtonWidget reloadButton;
    private ButtonWidget settingsButton;
    private ButtonWidget deleteButton;
    private ButtonWidget createButton;
    private ButtonWidget editButton;
    private ButtonWidget duplicateButton;

    public MacroScreen(MacroManager manager) {
        super(Text.literal("MacroV1"));
        this.manager = manager;
    }

    @Override
    protected void init() {
        syncSelectedIndex();
        int center = width / 2;
        int top = height / 2 - 76;

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), button -> selectRelative(-1))
                .dimensions(center - 126, top, 24, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), button -> selectRelative(1))
                .dimensions(center + 102, top, 24, 20)
                .build());
        playButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.play"), button -> manager.playSelected(0, -1))
                .dimensions(center - 100, top + 28, 96, 20)
                .build());
        recordButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.record"), button -> {
            if (manager.isRecording()) {
                manager.stopRecordingAndSave();
            } else {
                manager.startRecording(manager.getSelectedMacro());
            }
        }).dimensions(center + 4, top + 28, 96, 20).build());
        stopButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.stop"), button -> {
            if (manager.isRecording()) {
                manager.stopRecordingAndSave();
            }
            if (manager.isPlaying()) {
                manager.stopPlayback();
            }
        }).dimensions(center - 100, top + 52, 96, 20).build());
        pauseButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.pause"), button -> manager.togglePausePlayback())
                .dimensions(center + 4, top + 52, 96, 20).build());
        clearButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.clear"), button -> manager.clearSelected())
                .dimensions(center - 100, top + 76, 96, 20).build());
        reloadButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.reload"), button -> manager.reload())
                .dimensions(center + 4, top + 76, 96, 20).build());
        settingsButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.settings"), button -> {
                    if (client != null) {
                        client.setScreen(new MacroSettingsScreen(manager, this));
                    }
                })
                .dimensions(center - 100, top + 100, 96, 20)
                .build());
        deleteButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.delete"), button -> manager.deleteSelected())
                .dimensions(center + 4, top + 100, 96, 20)
                .build());
        createButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.create"), button -> {
            if (client != null) {
                client.setScreen(new CreateMacroScreen(manager, this));
            }
        }).dimensions(center - 100, top + 124, 200, 20).build());
        editButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.edit_actions"), button -> {
            if (client != null) {
                client.setScreen(new EditMacroScreen(manager, this));
            }
        }).dimensions(center - 100, top + 148, 200, 20).build());
        duplicateButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.duplicate"), button -> manager.duplicateSelected())
                .dimensions(center - 100, top + 172, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.folder"), button -> net.minecraft.util.Util.getOperatingSystem().open(manager.getStorage().getMacroDirectory()))
                .dimensions(center + 4, top + 172, 96, 20)
                .build());
    }

    @Override
    public void tick() {
        boolean hasMacro = !manager.getMacros().isEmpty();
        Macro macro = hasMacro ? manager.getSelectedMacroObject() : null;
        boolean hasActions = macro != null && !macro.actions.isEmpty();
        boolean recording = manager.isRecording();
        boolean playing = manager.isPlaying();

        recordButton.setMessage(Text.translatable(recording ? "macrov1.gui.save" : "macrov1.gui.record"));
        recordButton.active = hasMacro || recording;
        pauseButton.setMessage(Text.translatable(manager.isPaused() ? "macrov1.gui.resume" : "macrov1.gui.pause"));
        pauseButton.active = playing;
        stopButton.active = playing || recording;
        playButton.active = hasActions;
        clearButton.active = hasActions;
        deleteButton.active = hasMacro;
        duplicateButton.active = hasMacro;
        editButton.active = hasActions;
        settingsButton.active = hasMacro;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = width / 2;
        int top = height / 2 - 104;
        Macro macro = manager.getSelectedMacroObject();

        context.drawCenteredTextWithShadow(textRenderer, title, center, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(macro.name), center, top + 30, 0xAEEA00);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("macrov1.gui.actions", macro.actions.size()), center, top + 44, 0xCCCCCC);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("macrov1.gui.macro_line",
                manager.loopText(macro.settings.defaultLoopCount),
                macro.settings.defaultLoopDelayTicks,
                MacroHotkeys.displayName(macro.settings.hotkeyCode)), center, top + 58, 0xCCCCCC);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("macrov1.gui.footer"), center, top + 246, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void selectRelative(int offset) {
        List<Macro> macros = new ArrayList<>(manager.getMacros());
        if (macros.isEmpty()) {
            return;
        }

        selectedIndex = Math.floorMod(selectedIndex + offset, macros.size());
        manager.select(macros.get(selectedIndex).name);
    }

    private void syncSelectedIndex() {
        List<Macro> macros = new ArrayList<>(manager.getMacros());
        for (int index = 0; index < macros.size(); index++) {
            if (macros.get(index).name.equals(manager.getSelectedMacro())) {
                selectedIndex = index;
                return;
            }
        }
        selectedIndex = 0;
    }
}