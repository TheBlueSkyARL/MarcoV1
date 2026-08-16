package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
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
        super(Text.translatable("macrov1.gui.settings"));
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

        loopModeButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.loop_mode", loopModeText()), button -> {
            infiniteLoop = !infiniteLoop;
            loopCountField.active = !infiniteLoop;
            button.setMessage(Text.translatable("macrov1.gui.loop_mode", loopModeText()));
        }).dimensions(fieldLeft + 132, top + 28, 104, 20).build());
        hotkeyButton = addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.hotkey_label", MacroHotkeys.displayName(hotkeyCode)), button -> {
            capturingHotkey = true;
            button.setMessage(Text.translatable("macrov1.gui.press_any_key"));
        }).dimensions(fieldLeft + 66, top + 104, 124, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.current_server"), button -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.getCurrentServerEntry() != null) {
                serverField.setText(client.getCurrentServerEntry().address);
            }
        }).dimensions(fieldLeft, top + 166, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.clear_server"), button -> serverField.setText(""))
                .dimensions(fieldLeft + 98, top + 166, 92, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.stop_on_death", onOff(stopOnDeath)), button -> {
            stopOnDeath = !stopOnDeath;
            button.setMessage(Text.translatable("macrov1.gui.stop_on_death", onOff(stopOnDeath)));
        }).dimensions(left, top + 198, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.stop_on_screen", onOff(stopOnScreen)), button -> {
            stopOnScreen = !stopOnScreen;
            button.setMessage(Text.translatable("macrov1.gui.stop_on_screen", onOff(stopOnScreen)));
        }).dimensions(left + 220, top + 198, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.save"), button -> save())
                .dimensions(left, top + 234, 200, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("macrov1.gui.back"), button -> close())
                .dimensions(left + 220, top + 234, 200, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = width / 2;
        int left = center - 210;
        int top = Math.max(14, height / 2 - 142);

        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("macrov1.gui.settings_title", manager.getSelectedMacro()), center, top, 0xFFFFFF);
        drawOption(context, Text.translatable("macrov1.gui.opt_loop"), Text.translatable("macrov1.gui.opt_loop_desc"), left, top + 28);
        drawOption(context, Text.translatable("macrov1.gui.opt_random"), Text.translatable("macrov1.gui.opt_random_desc"), left, top + 66);
        drawOption(context, Text.translatable("macrov1.gui.opt_safety"), Text.translatable("macrov1.gui.opt_safety_desc"), left, top + 104);
        drawOption(context, Text.translatable("macrov1.gui.opt_server"), Text.translatable("macrov1.gui.opt_server_desc"), left, top + 142);
        drawHint(context, Text.translatable("macrov1.gui.tips"), left, top + 222);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (capturingHotkey) {
            int keyCode = keyInput.key();
            hotkeyCode = keyCode == 256 || keyCode == 259 || keyCode == 261 ? -1 : keyCode;
            capturingHotkey = false;
            hotkeyButton.setMessage(Text.translatable("macrov1.gui.hotkey_label", MacroHotkeys.displayName(hotkeyCode)));
            return true;
        }

        return super.keyPressed(keyInput);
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

    private void drawOption(DrawContext context, Text label, Text description, int x, int y) {
        context.drawTextWithShadow(textRenderer, label, x, y, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, description, x, y + 11, 0xA8A8A8);
    }

    private void drawHint(DrawContext context, Text description, int x, int y) {
        context.drawTextWithShadow(textRenderer, description, x, y, 0xFFD966);
    }

    private String onOff(boolean value) {
        return Text.translatable(value ? "macrov1.gui.on" : "macrov1.gui.off").getString();
    }

    private String loopModeText() {
        return Text.translatable(infiniteLoop ? "macrov1.gui.infinite" : "macrov1.gui.count").getString();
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
