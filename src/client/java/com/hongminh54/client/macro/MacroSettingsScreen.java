package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class MacroSettingsScreen extends Screen {
    private final MacroManager manager;
    private final Screen parent;
    private TextFieldWidget loopCountField;
    private TextFieldWidget loopDelayField;
    private TextFieldWidget randomMinField;
    private TextFieldWidget randomMaxField;
    private TextFieldWidget minimumHealthField;
    private TextFieldWidget serverField;
    private boolean stopOnDeath;
    private boolean stopOnScreen;
    private int hotkeyCode;
    private boolean capturingHotkey;
    private boolean infiniteLoop;
    private ButtonWidget hotkeyButton;
    private ButtonWidget loopModeButton;

    public MacroSettingsScreen(MacroManager manager, Screen parent) {
        super(Text.literal("Macro Settings"));
        this.manager = manager;
        this.parent = parent;
        MacroSettings settings = manager.getSelectedMacroObject().settings;
        this.stopOnDeath = settings.stopOnDeath;
        this.stopOnScreen = settings.stopWhenScreenOpen;
        this.hotkeyCode = settings.hotkeyCode;
        this.infiniteLoop = settings.defaultLoopCount < 0;
    }

    @Override
    protected void init() {
        Macro macro = manager.getSelectedMacroObject();
        MacroSettings settings = macro.settings;
        int center = width / 2;
        int left = center - 210;
        int fieldLeft = center + 6;
        int top = Math.max(14, height / 2 - 142);

        loopCountField = addTextField(fieldLeft, top + 28, 58, settings.defaultLoopCount < 0 ? "1" : Integer.toString(settings.defaultLoopCount));
        loopCountField.active = !infiniteLoop;
        loopDelayField = addTextField(fieldLeft + 66, top + 28, 58, Integer.toString(settings.defaultLoopDelayTicks));
        randomMinField = addTextField(fieldLeft, top + 66, 58, Integer.toString(settings.randomDelayMinTicks));
        randomMaxField = addTextField(fieldLeft + 66, top + 66, 58, Integer.toString(settings.randomDelayMaxTicks));
        minimumHealthField = addTextField(fieldLeft, top + 104, 58, Float.toString(settings.minimumHealth));
        serverField = addTextField(fieldLeft, top + 142, 190, settings.serverAddress == null ? "" : settings.serverAddress);

        loopModeButton = addDrawableChild(ButtonWidget.builder(Text.literal("Loop: " + (infiniteLoop ? "Infinite" : "Count")), button -> {
            infiniteLoop = !infiniteLoop;
            loopCountField.active = !infiniteLoop;
            button.setMessage(Text.literal("Loop: " + (infiniteLoop ? "Infinite" : "Count")));
        }).dimensions(fieldLeft + 132, top + 28, 104, 20).build());
        hotkeyButton = addDrawableChild(ButtonWidget.builder(Text.literal("Hotkey: " + MacroHotkeys.displayName(hotkeyCode)), button -> {
            capturingHotkey = true;
            button.setMessage(Text.literal("Press any key..."));
        }).dimensions(fieldLeft + 66, top + 104, 124, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Current Server"), button -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.getCurrentServerEntry() != null) {
                serverField.setText(client.getCurrentServerEntry().address);
            }
        }).dimensions(fieldLeft, top + 166, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Clear Server"), button -> serverField.setText(""))
                .dimensions(fieldLeft + 98, top + 166, 92, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop on death: " + onOff(stopOnDeath)), button -> {
            stopOnDeath = !stopOnDeath;
            button.setMessage(Text.literal("Stop on death: " + onOff(stopOnDeath)));
        }).dimensions(left, top + 198, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Stop on screen: " + onOff(stopOnScreen)), button -> {
            stopOnScreen = !stopOnScreen;
            button.setMessage(Text.literal("Stop on screen: " + onOff(stopOnScreen)));
        }).dimensions(left + 220, top + 198, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> save())
                .dimensions(left, top + 234, 200, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
                .dimensions(left + 220, top + 234, 200, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = width / 2;
        int left = center - 210;
        int top = Math.max(14, height / 2 - 142);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Settings: " + manager.getSelectedMacro()), center, top, 0xFFFFFF);
        drawOption(context, "Loop count / loop delay", "How many times to repeat, and delay between loops in ticks.", left, top + 28);
        drawOption(context, "Random action delay", "Adds a random delay after actions. Use min and max ticks.", left, top + 66);
        drawOption(context, "Safety / hotkey", "Minimum health stops playback. Hotkey starts this macro.", left, top + 104);
        drawOption(context, "Server binding", "Leave empty for any server, or bind this macro to one address.", left, top + 142);
        drawHint(context, "Tips: 20 ticks = 1 second. Infinite loop runs until Stop is pressed.", left, top + 222);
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
            hotkeyButton.setMessage(Text.literal("Hotkey: " + MacroHotkeys.displayName(hotkeyCode)));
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

    private void save() {
        manager.setDefaultLoop(infiniteLoop ? -1 : parseInt(loopCountField.getText(), 1), parseInt(loopDelayField.getText(), 0));
        manager.setRandomDelay(parseInt(randomMinField.getText(), 0), parseInt(randomMaxField.getText(), 0));
        manager.setMinimumHealth(parseFloat(minimumHealthField.getText(), 0.0F));
        manager.setHotkeyCode(hotkeyCode);
        manager.setStopOnDeath(stopOnDeath);
        manager.setStopWhenScreenOpen(stopOnScreen);
        manager.bindServer(serverField.getText());
        close();
    }

    private TextFieldWidget addTextField(int x, int y, int width, String text) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, width, 20, Text.empty());
        field.setText(text);
        addDrawableChild(field);
        return field;
    }

    private void drawLabel(DrawContext context, String label, int x, int y) {
        context.drawTextWithShadow(textRenderer, Text.literal(label), x, y, 0xDDDDDD);
    }

    private void drawOption(DrawContext context, String label, String description, int x, int y) {
        context.drawTextWithShadow(textRenderer, Text.literal(label), x, y, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal(description), x, y + 11, 0xA8A8A8);
    }

    private void drawHint(DrawContext context, String description, int x, int y) {
        context.drawTextWithShadow(textRenderer, Text.literal(description), x, y, 0xFFD966);
    }

    private String onOff(boolean value) {
        return value ? "ON" : "OFF";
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
