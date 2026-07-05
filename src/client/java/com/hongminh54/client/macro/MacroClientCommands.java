package com.hongminh54.client.macro;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class MacroClientCommands {
    private MacroClientCommands() {
    }

    public static void register(MacroManager manager) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(literal("macro")
                .then(literal("list").executes(context -> list(manager)))
                .then(literal("select")
                        .then(argument("name", StringArgumentType.word())
                                .executes(context -> {
                                    manager.select(StringArgumentType.getString(context, "name"));
                                    return 1;
                                })))
                .then(literal("create")
                        .then(argument("name", StringArgumentType.word())
                                .executes(context -> {
                                    manager.createMacro(StringArgumentType.getString(context, "name"), new MacroSettings(), null);
                                    return 1;
                                })))
                .then(literal("record")
                        .then(literal("start")
                                .then(argument("name", StringArgumentType.word())
                                        .executes(context -> {
                                            manager.startRecording(StringArgumentType.getString(context, "name"));
                                            return 1;
                                        })))
                        .then(literal("stop")
                                .executes(context -> {
                                    manager.stopRecordingAndSave();
                                    return 1;
                                })))
                .then(literal("play")
                        .executes(context -> {
                            manager.playSelected(0, -1);
                            return 1;
                        })
                        .then(argument("name", StringArgumentType.word())
                                .executes(context -> {
                                    manager.play(StringArgumentType.getString(context, "name"), 0, -1);
                                    return 1;
                                }))
                        .then(literal("loop")
                                .then(argument("count", IntegerArgumentType.integer(1))
                                        .then(argument("delayTicks", IntegerArgumentType.integer(0))
                                                .executes(context -> {
                                                    manager.playSelected(
                                                            IntegerArgumentType.getInteger(context, "count"),
                                                            IntegerArgumentType.getInteger(context, "delayTicks")
                                                    );
                                                    return 1;
                                                }))))
                        .then(literal("forever")
                                .then(argument("delayTicks", IntegerArgumentType.integer(0))
                                        .executes(context -> {
                                            manager.playSelected(-1, IntegerArgumentType.getInteger(context, "delayTicks"));
                                            return 1;
                                        }))))
                .then(literal("stop")
                        .executes(context -> {
                            manager.stopPlayback();
                            return 1;
                        }))
                .then(literal("pause")
                        .executes(context -> {
                            manager.togglePausePlayback();
                            return 1;
                        }))
                .then(literal("clear")
                        .executes(context -> {
                            manager.clearSelected();
                            return 1;
                        }))
                .then(literal("rename")
                        .then(argument("name", StringArgumentType.word())
                                .executes(context -> {
                                    manager.renameSelected(StringArgumentType.getString(context, "name"));
                                    return 1;
                                })))
                .then(literal("delete")
                        .executes(context -> {
                            manager.deleteSelected();
                            return 1;
                        }))
                .then(literal("duplicate")
                        .executes(context -> {
                            manager.duplicateSelected();
                            return 1;
                        }))
                .then(literal("folder")
                        .executes(context -> {
                            net.minecraft.util.Util.getOperatingSystem().open(manager.getStorage().getMacroDirectory());
                            return 1;
                        }))
                .then(literal("add")
                        .then(literal("wait")
                                .then(argument("ticks", IntegerArgumentType.integer(1))
                                        .executes(context -> {
                                            manager.addAction(MacroAction.waitTicks(IntegerArgumentType.getInteger(context, "ticks")));
                                            return 1;
                                        })))
                        .then(literal("chat")
                                .then(argument("message", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            manager.addAction(MacroAction.chat(StringArgumentType.getString(context, "message")));
                                            return 1;
                                        })))
                        .then(literal("command")
                                .then(argument("command", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            manager.addAction(MacroAction.command(StringArgumentType.getString(context, "command")));
                                            return 1;
                                        })))
                        .then(literal("key")
                                .then(argument("key", StringArgumentType.word())
                                        .then(argument("ticks", IntegerArgumentType.integer(1))
                                                .executes(context -> {
                                                    manager.addAction(MacroAction.key(
                                                            StringArgumentType.getString(context, "key"),
                                                            IntegerArgumentType.getInteger(context, "ticks")
                                                    ));
                                                    return 1;
                                                }))))
                        .then(literal("key-down")
                                .then(argument("key", StringArgumentType.word())
                                        .executes(context -> {
                                            manager.addAction(MacroAction.keyDown(StringArgumentType.getString(context, "key")));
                                            return 1;
                                        })))
                        .then(literal("key-up")
                                .then(argument("key", StringArgumentType.word())
                                        .executes(context -> {
                                            manager.addAction(MacroAction.keyUp(StringArgumentType.getString(context, "key")));
                                            return 1;
                                        }))))
                .then(literal("settings")
                        .then(literal("show")
                                .executes(context -> {
                                    manager.showSettings();
                                    return 1;
                                }))
                        .then(literal("loop")
                                .then(argument("count", IntegerArgumentType.integer(-1))
                                        .then(argument("delayTicks", IntegerArgumentType.integer(0))
                                                .executes(context -> {
                                                    manager.setDefaultLoop(
                                                            IntegerArgumentType.getInteger(context, "count"),
                                                            IntegerArgumentType.getInteger(context, "delayTicks")
                                                    );
                                                    return 1;
                                                }))))
                        .then(literal("random-delay")
                                .then(argument("minTicks", IntegerArgumentType.integer(0))
                                        .then(argument("maxTicks", IntegerArgumentType.integer(0))
                                                .executes(context -> {
                                                    manager.setRandomDelay(
                                                            IntegerArgumentType.getInteger(context, "minTicks"),
                                                            IntegerArgumentType.getInteger(context, "maxTicks")
                                                    );
                                                    return 1;
                                                }))))
                        .then(literal("stop-on-death")
                                .then(argument("enabled", BoolArgumentType.bool())
                                        .executes(context -> {
                                            manager.setStopOnDeath(BoolArgumentType.getBool(context, "enabled"));
                                            return 1;
                                        })))
                        .then(literal("stop-on-screen")
                                .then(argument("enabled", BoolArgumentType.bool())
                                        .executes(context -> {
                                            manager.setStopWhenScreenOpen(BoolArgumentType.getBool(context, "enabled"));
                                            return 1;
                                        })))
                        .then(literal("minimum-health")
                                .then(argument("health", FloatArgumentType.floatArg(0.0F))
                                        .executes(context -> {
                                            manager.setMinimumHealth(FloatArgumentType.getFloat(context, "health"));
                                            return 1;
                                        })))
                        .then(literal("hotkey")
                                .then(argument("key", StringArgumentType.word())
                                        .executes(context -> {
                                            manager.setHotkeyCode(MacroHotkeys.fromName(StringArgumentType.getString(context, "key")));
                                            return 1;
                                        })))
                        .then(literal("server")
                                .then(literal("clear")
                                        .executes(context -> {
                                            manager.bindServer("");
                                            return 1;
                                        }))
                                .then(literal("current")
                                        .executes(context -> {
                                            manager.bindCurrentServer();
                                            return 1;
                                        }))
                                .then(argument("address", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            manager.bindServer(StringArgumentType.getString(context, "address"));
                                            return 1;
                                        }))))));
    }

    private static int list(MacroManager manager) {
        MacroStatus.info("Macro folder: " + manager.getStorage().getMacroDirectory());
        MacroStatus.info("Supported keys: " + KeyActionResolver.supportedKeyNames());
        if (manager.getMacros().isEmpty()) {
            MacroStatus.info("No macros saved.");
            return 1;
        }

        for (Macro macro : manager.getMacros()) {
            MacroStatus.info((macro.name.equals(manager.getSelectedMacro()) ? "* " : "- ") + macro.name + " (" + macro.actions.size() + " actions)");
        }
        return 1;
    }
}
