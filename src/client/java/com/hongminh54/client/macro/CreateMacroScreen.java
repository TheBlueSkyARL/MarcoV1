package com.hongminh54.client.macro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class CreateMacroScreen extends Screen {
    private final MacroManager manager;
    private final Screen parent;
    private TextFieldWidget nameField;
    private TextFieldWidget loopCountField;
    private TextFieldWidget loopDelayField;
    private TextFieldWidget randomMinField;
    private TextFieldWidget randomMaxField;
    private TextFieldWidget minimumHealthField;
    private TextFieldWidget messageField;
    private boolean stopOnDeath = true;
    private boolean stopOnScreen;
    private int hotkeyCode = -1;
    private boolean commandAction;
    private boolean capturingHotkey;
    private boolean infiniteLoop;
    private ButtonWidget hotkeyButton;
    private ButtonWidget loopModeButton;

    public CreateMacroScreen(MacroManager manager, Screen parent) {
        super(Text.literal("Create Macro"));
        this.manager = manager;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int left = center - 152;
        int fieldLeft = center - 44;
        int top = Math.max(18, height / 2 - 118);
        int fieldWidth = 196;

        nameField = addTextField(fieldLeft, top + 22, fieldWidth, "new_macro");
        loopCountField = addTextField(fieldLeft, top + 48, 58, "1");
        loopDelayField = addTextField(fieldLeft + 68, top + 48, 58, "0");
        randomMinField = addTextField(fieldLeft, top + 74, 58, "0");
        randomMaxField = addTextField(fieldLeft + 68, top + 74, 58, "0");
        minimumHealthField = addTextField(fieldLeft, top + 100, 58, "0");
        messageField = addTextField(fieldLeft, top + 126, fieldWidth, "");

        hotkeyButton = addDrawableChild(ButtonWidget.builder(Text.literal("Keybind: " + MacroHotkeys.displayName(hotkeyCode)), button -> {
            capturingHotkey = true;
            button.setMessage(Text.literal("Press any key..."));
        }).dimensions(fieldLeft + 68, top + 100, 128, 20).build());
        loopModeButton = addDrawableChild(ButtonWidget.builder(Text.literal("Loop: Count"), button -> {
            infiniteLoop = !infiniteLoop;
            loopCountField.active = !infiniteLoop;
            button.setMessage(Text.literal("Loop: " + (infiniteLoop ? "Infinite" : "Count")));
        }).dimensions(fieldLeft + 136, top + 48, 60, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Stop on death: ON"), button -> {
            stopOnDeath = !stopOnDeath;
            button.setMessage(Text.literal("Stop on death: " + (stopOnDeath ? "ON" : "OFF")));
        }).dimensions(left, top + 154, 146, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop on screen: OFF"), button -> {
            stopOnScreen = !stopOnScreen;
            button.setMessage(Text.literal("Stop on screen: " + (stopOnScreen ? "ON" : "OFF")));
        }).dimensions(left + 156, top + 154, 146, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("First action: Chat"), button -> {
            commandAction = !commandAction;
            button.setMessage(Text.literal("First action: " + (commandAction ? "Command" : "Chat")));
        }).dimensions(left, top + 180, 146, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Create"), button -> create())
                .dimensions(left + 156, top + 180, 146, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
                .dimensions(left, top + 206, 302, 20)
                .build());
        setInitialFocus(nameField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = width / 2;
        int left = center - 152;
        int top = Math.max(18, height / 2 - 118);

        context.drawCenteredTextWithShadow(textRenderer, title, center, top, 0xFFFFFF);
        drawLabel(context, "Name", left, top + 28);
        drawLabel(context, "Loop / Delay", left, top + 54);
        drawLabel(context, "Random Delay", left, top + 80);
        drawLabel(context, "Min Health", left, top + 106);
        drawLabel(context, "Message", left, top + 132);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (capturingHotkey) {
            hotkeyCode = keyCode == 256 || keyCode == 259 || keyCode == 261 ? -1 : keyCode;
            capturingHotkey = false;
            hotkeyButton.setMessage(Text.literal("Keybind: " + MacroHotkeys.displayName(hotkeyCode)));
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    private TextFieldWidget addTextField(int x, int y, int width, String text) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, width, 20, Text.empty());
        field.setText(text);
        addDrawableChild(field);
        return field;
    }

    private void create() {
        MacroSettings settings = new MacroSettings();
        settings.defaultLoopCount = infiniteLoop ? -1 : parseInt(loopCountField.getText(), 1);
        settings.defaultLoopDelayTicks = parseInt(loopDelayField.getText(), 0);
        settings.randomDelayMinTicks = parseInt(randomMinField.getText(), 0);
        settings.randomDelayMaxTicks = parseInt(randomMaxField.getText(), 0);
        settings.minimumHealth = parseFloat(minimumHealthField.getText(), 0.0F);
        settings.stopOnDeath = stopOnDeath;
        settings.stopWhenScreenOpen = stopOnScreen;
        settings.hotkeyCode = hotkeyCode;

        MacroAction firstAction = null;
        String message = messageField.getText().trim();
        if (!message.isBlank()) {
            firstAction = commandAction ? MacroAction.command(message) : MacroAction.chat(message);
        }

        if (manager.createMacro(nameField.getText(), settings, firstAction)) {
            close();
        }
    }

    private void drawLabel(DrawContext context, String label, int x, int y) {
        context.drawTextWithShadow(textRenderer, Text.literal(label), x, y, 0xDDDDDD);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private float parseFloat(String value, float fallback) {
        try {
            return Float.parseFloat(value.trim());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
