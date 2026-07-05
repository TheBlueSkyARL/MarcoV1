package com.hongminh54.client;

import com.hongminh54.client.macro.MacroClientBridge;
import com.hongminh54.client.macro.MacroClientCommands;
import com.hongminh54.client.macro.MacroKeyBindings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class MacroV1Client implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MacroClientBridge.manager().initialize();
        MacroKeyBindings.register();
        MacroClientCommands.register(MacroClientBridge.manager());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MacroKeyBindings.tick(MacroClientBridge.manager());
            MacroClientBridge.manager().tick();
        });
    }
}
