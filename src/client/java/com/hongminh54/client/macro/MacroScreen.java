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
        addDrawableChild(ButtonWidget.builder(Text.literal("Play"), button -> manager.playSelected(0, -1))
                .dimensions(center - 100, top + 28, 96, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal(manager.isRecording() ? "Save" : "Record"), button -> {
            if (manager.isRecording()) {
                manager.stopRecordingAndSave();
            } else {
                manager.startRecording(manager.getSelectedMacro());
            }
            refresh();
        }).dimensions(center + 4, top + 28, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop"), button -> manager.stopPlayback())
                .dimensions(center - 100, top + 52, 96, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal(manager.isPaused() ? "Resume" : "Pause"), button -> {
            manager.togglePausePlayback();
            refresh();
        }).dimensions(center + 4, top + 52, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Clear"), button -> {
            manager.clearSelected();
            refresh();
        }).dimensions(center - 100, top + 76, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reload"), button -> {
            manager.reload();
            refresh();
        }).dimensions(center + 4, top + 76, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Settings"), button -> {
                    if (client != null) {
                        client.setScreen(new MacroSettingsScreen(manager, this));
                    }
                })
                .dimensions(center - 100, top + 100, 96, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), button -> {
                    manager.deleteSelected();
                    refresh();
                }).dimensions(center + 4, top + 100, 96, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Create Macro"), button -> {
            if (client != null) {
                client.setScreen(new CreateMacroScreen(manager, this));
            }
        }).dimensions(center - 100, top + 124, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Edit Actions"), button -> {
            if (client != null) {
                client.setScreen(new EditMacroScreen(manager, this));
            }
        }).dimensions(center - 100, top + 148, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Duplicate"), button -> {
            manager.duplicateSelected();
            refresh();
        }).dimensions(center - 100, top + 172, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Folder"), button -> net.minecraft.util.Util.getOperatingSystem().open(manager.getStorage().getMacroDirectory()))
                .dimensions(center + 4, top + 172, 96, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = width / 2;
        int top = height / 2 - 104;
        Macro macro = manager.getSelectedMacroObject();

        context.drawCenteredTextWithShadow(textRenderer, title, center, top, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(macro.name), center, top + 30, 0xAEEA00);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(macro.actions.size() + " actions"), center, top + 44, 0xCCCCCC);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Loop " + manager.loopText(macro.settings.defaultLoopCount)
                + " | Delay " + macro.settings.defaultLoopDelayTicks
                + " | Hotkey " + MacroHotkeys.displayName(macro.settings.hotkeyCode)), center, top + 58, 0xCCCCCC);
        context.drawTextWithShadow(textRenderer, Text.literal("F7 Menu  F8 Play  F9 Record  F10 Stop  F11 Pause"), center - 144, top + 246, 0xAAAAAA);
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
        refresh();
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

    private void refresh() {
        if (client != null) {
            client.setScreen(new MacroScreen(manager));
        }
    }
}
