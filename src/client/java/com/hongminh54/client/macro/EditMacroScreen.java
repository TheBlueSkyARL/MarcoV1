package com.hongminh54.client.macro;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class EditMacroScreen extends Screen {
    private static final int VISIBLE_ACTIONS = 7;

    private final MacroManager manager;
    private final Screen parent;
    private TextFieldWidget valueField;
    private TextFieldWidget ticksField;
    private int selectedIndex = -1;
    private int scrollOffset;
    private MacroActionType editingType = MacroActionType.WAIT;
    private String initialValue = "";
    private String initialTicks = "20";

    public EditMacroScreen(MacroManager manager, Screen parent) {
        super(Text.literal("Edit Macro"));
        this.manager = manager;
        this.parent = parent;
    }

    private EditMacroScreen(MacroManager manager, Screen parent, int selectedIndex, int scrollOffset, MacroActionType editingType, String value, String ticks) {
        this(manager, parent);
        this.selectedIndex = selectedIndex;
        this.scrollOffset = scrollOffset;
        this.editingType = editingType;
        this.initialValue = value;
        this.initialTicks = ticks;
    }

    @Override
    protected void init() {
        int left = leftColumn();
        int right = rightColumn();
        int top = top();
        int listWidth = columnWidth();
        int editorWidth = columnWidth();

        addDrawableChild(ButtonWidget.builder(Text.literal("Up"), button -> {
            if (selectedIndex > 0) {
                manager.moveAction(selectedIndex, -1);
                selectedIndex--;
                ensureSelectedVisible();
                refresh();
            }
        }).dimensions(left, top + 176, listWidth / 4 - 4, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Down"), button -> {
            Macro macro = manager.getSelectedMacroObject();
            if (selectedIndex >= 0 && selectedIndex < macro.actions.size() - 1) {
                manager.moveAction(selectedIndex, 1);
                selectedIndex++;
                ensureSelectedVisible();
                refresh();
            }
        }).dimensions(left + listWidth / 4, top + 176, listWidth / 4 - 4, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Copy"), button -> {
            if (selectedIndex >= 0) {
                manager.duplicateAction(selectedIndex);
                selectedIndex++;
                ensureSelectedVisible();
                refresh();
            }
        }).dimensions(left + listWidth / 2, top + 176, listWidth / 4 - 4, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), button -> {
            if (selectedIndex >= 0) {
                manager.deleteAction(selectedIndex);
                Macro macro = manager.getSelectedMacroObject();
                selectedIndex = Math.min(selectedIndex, macro.actions.size() - 1);
                ensureSelectedVisible();
                refresh();
            }
        }).dimensions(left + listWidth * 3 / 4, top + 176, listWidth / 4, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Type: " + typeLabel()), button -> {
            editingType = nextType(editingType);
            button.setMessage(Text.literal("Type: " + typeLabel()));
        }).dimensions(right, top + 28, editorWidth, 20).build());

        valueField = new TextFieldWidget(textRenderer, right, top + 74, editorWidth, 20, Text.empty());
        valueField.setMaxLength(256);
        ticksField = new TextFieldWidget(textRenderer, right, top + 120, Math.min(100, editorWidth), 20, Text.empty());
        valueField.setText(initialValue);
        ticksField.setText(initialTicks);
        addDrawableChild(valueField);
        addDrawableChild(ticksField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Load Selected"), button -> loadSelected())
                .dimensions(right, top + 148, editorWidth, 20)
                .build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Add"), button -> {
            int target = selectedIndex < 0 ? manager.getSelectedMacroObject().actions.size() : selectedIndex + 1;
            manager.insertAction(target, buildAction());
            selectedIndex = target;
            ensureSelectedVisible();
            refresh();
        }).dimensions(right, top + 174, editorWidth / 2 - 4, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Update"), button -> {
            if (selectedIndex >= 0) {
                manager.updateAction(selectedIndex, buildAction());
                refresh();
            }
        }).dimensions(right + editorWidth / 2 + 4, top + 174, editorWidth / 2 - 4, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
                .dimensions(right, top + 202, editorWidth, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        Macro macro = manager.getSelectedMacroObject();
        int center = width / 2;
        int left = leftColumn();
        int right = rightColumn();
        int top = top();

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Edit: " + macro.name), center, top - 14, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Actions"), left, top + 8, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Action Editor"), right, top + 8, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Value"), right, top + 60, 0xDDDDDD);
        context.drawTextWithShadow(textRenderer, Text.literal("Ticks"), right, top + 106, 0xDDDDDD);

        renderActionList(context, macro.actions, left, top + 28);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int left = leftColumn();
        int top = top() + 28;
        int listWidth = columnWidth();
        List<MacroAction> actions = manager.getSelectedMacroObject().actions;
        for (int row = 0; row < VISIBLE_ACTIONS; row++) {
            int index = scrollOffset + row;
            if (index >= actions.size()) {
                break;
            }

            int y = top + row * 20;
            if (mouseX >= left && mouseX <= left + listWidth && mouseY >= y && mouseY <= y + 18) {
                selectedIndex = index;
                loadSelected();
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, manager.getSelectedMacroObject().actions.size() - VISIBLE_ACTIONS);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(verticalAmount)));
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    private void renderActionList(DrawContext context, List<MacroAction> actions, int x, int y) {
        int listWidth = columnWidth();
        for (int row = 0; row < VISIBLE_ACTIONS; row++) {
            int index = scrollOffset + row;
            int rowY = y + row * 20;
            int color = index == selectedIndex ? 0xFF66AA33 : 0xAA000000;
            context.fill(x, rowY, x + listWidth, rowY + 18, color);
            if (index < actions.size()) {
                String text = index + 1 + ". " + actions.get(index).displayText();
                context.drawTextWithShadow(textRenderer, Text.literal(trim(text, Math.max(18, listWidth / 7))), x + 4, rowY + 5, 0xFFFFFF);
            } else {
                context.drawTextWithShadow(textRenderer, Text.literal("- empty -"), x + 4, rowY + 5, 0x777777);
            }
        }
    }

    private void loadSelected() {
        Macro macro = manager.getSelectedMacroObject();
        if (selectedIndex < 0 || selectedIndex >= macro.actions.size()) {
            return;
        }

        MacroAction action = macro.actions.get(selectedIndex);
        editingType = action.type == null ? MacroActionType.WAIT : action.type;
        valueField.setText(action.value == null ? "" : action.value);
        ticksField.setText(Integer.toString(Math.max(1, action.ticks)));
    }

    private MacroAction buildAction() {
        String value = valueField.getText().trim();
        int ticks = parseInt(ticksField.getText(), 1);
        return switch (editingType) {
            case WAIT -> MacroAction.waitTicks(ticks);
            case CHAT -> MacroAction.chat(value);
            case COMMAND -> MacroAction.command(value);
            case KEY -> MacroAction.key(value.isBlank() ? "forward" : value, ticks);
            case KEY_DOWN -> MacroAction.keyDown(value.isBlank() ? "forward" : value);
            case KEY_UP -> MacroAction.keyUp(value.isBlank() ? "forward" : value);
        };
    }

    private MacroActionType nextType(MacroActionType type) {
        MacroActionType[] values = MacroActionType.values();
        return values[(type.ordinal() + 1) % values.length];
    }

    private String typeLabel() {
        return editingType.name().toLowerCase();
    }

    private void ensureSelectedVisible() {
        if (selectedIndex < scrollOffset) {
            scrollOffset = selectedIndex;
        }
        if (selectedIndex >= scrollOffset + VISIBLE_ACTIONS) {
            scrollOffset = selectedIndex - VISIBLE_ACTIONS + 1;
        }
        scrollOffset = Math.max(0, scrollOffset);
    }

    private void refresh() {
        if (client != null) {
            client.setScreen(new EditMacroScreen(
                    manager,
                    parent,
                    selectedIndex,
                    scrollOffset,
                    editingType,
                    valueField == null ? initialValue : valueField.getText(),
                    ticksField == null ? initialTicks : ticksField.getText()
            ));
        }
    }

    private int parseInt(String value, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(value.trim()));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private String trim(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private int columnWidth() {
        return Math.min(260, Math.max(170, (width - 54) / 2));
    }

    private int leftColumn() {
        int gap = 18;
        int totalWidth = columnWidth() * 2 + gap;
        return Math.max(10, (width - totalWidth) / 2);
    }

    private int rightColumn() {
        return leftColumn() + columnWidth() + 18;
    }

    private int top() {
        return Math.max(18, height / 2 - 110);
    }
}
