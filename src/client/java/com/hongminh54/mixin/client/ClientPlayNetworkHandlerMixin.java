package com.hongminh54.mixin.client;

import com.hongminh54.client.macro.MacroClientBridge;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "sendChatMessage", at = @At("HEAD"))
    private void macrov1$recordChatMessage(String content, CallbackInfo ci) {
        MacroClientBridge.recordChat(content);
    }

    @Inject(method = "sendChatCommand", at = @At("HEAD"))
    private void macrov1$recordChatCommand(String command, CallbackInfo ci) {
        MacroClientBridge.recordCommand(command);
    }
}
