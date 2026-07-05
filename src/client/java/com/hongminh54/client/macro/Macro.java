package com.hongminh54.client.macro;

import java.util.ArrayList;
import java.util.List;

public class Macro {
    public int version = 1;
    public String name = "default";
    public String description = "";
    public MacroSettings settings = new MacroSettings();
    public List<MacroAction> actions = new ArrayList<>();

    public Macro() {
    }

    public Macro(String name) {
        this.name = MacroNames.clean(name);
    }
}
