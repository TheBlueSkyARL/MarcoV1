package com.hongminh54.client.macro;

public final class MacroNames {
    private MacroNames() {
    }

    public static String clean(String value) {
        if (value == null || value.isBlank()) {
            return "default";
        }

        String cleaned = value.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        return cleaned.isBlank() ? "default" : cleaned;
    }
}
