package com.hongminh54.client.macro;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

import java.util.LinkedHashMap;
import java.util.Map;

public final class KeyActionResolver {
    private KeyActionResolver() {
    }

    public static Map<String, KeyBinding> supportedKeys() {
        MinecraftClient client = MinecraftClient.getInstance();
        Map<String, KeyBinding> keys = new LinkedHashMap<>();
        if (client.options == null) {
            return keys;
        }

        keys.put("forward", client.options.forwardKey);
        keys.put("back", client.options.backKey);
        keys.put("left", client.options.leftKey);
        keys.put("right", client.options.rightKey);
        keys.put("jump", client.options.jumpKey);
        keys.put("sneak", client.options.sneakKey);
        keys.put("sprint", client.options.sprintKey);
        keys.put("attack", client.options.attackKey);
        keys.put("use", client.options.useKey);
        return keys;
    }

    public static KeyBinding resolve(String keyName) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null || keyName == null) {
            return null;
        }

        return switch (keyName.toLowerCase()) {
            case "forward", "w" -> client.options.forwardKey;
            case "back", "backward", "s" -> client.options.backKey;
            case "left", "a" -> client.options.leftKey;
            case "right", "d" -> client.options.rightKey;
            case "jump", "space" -> client.options.jumpKey;
            case "sneak", "shift" -> client.options.sneakKey;
            case "sprint", "ctrl" -> client.options.sprintKey;
            case "attack", "left_click" -> client.options.attackKey;
            case "use", "right_click" -> client.options.useKey;
            default -> null;
        };
    }

    public static String supportedKeyNames() {
        return String.join(", ", supportedKeys().keySet());
    }
}
