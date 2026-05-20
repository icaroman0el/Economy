package com.seuservidor.economy.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.gui.KeyGui;
import com.seuservidor.economy.util.PermissionChecks;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.argument.GameProfileArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class KeyCommand {
    private KeyCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("keys")
                .executes(context -> listOwn(context.getSource()))
                .then(CommandManager.literal("gui")
                        .executes(context -> gui(context.getSource()))));
        dispatcher.register(CommandManager.literal("keyring")
                .executes(context -> gui(context.getSource())));
        dispatcher.register(CommandManager.literal("key")
                .requires(PermissionChecks::canUseAdminCommands)
                .then(CommandManager.literal("give")
                        .then(CommandManager.argument("player", GameProfileArgumentType.gameProfile())
                                .then(CommandManager.argument("key", StringArgumentType.word())
                                        .then(CommandManager.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(context -> give(
                                                        context.getSource(),
                                                        CommandProfiles.single(context, "player"),
                                                        StringArgumentType.getString(context, "key"),
                                                        IntegerArgumentType.getInteger(context, "amount")
                                                ))))))
                .then(CommandManager.literal("take")
                        .then(CommandManager.argument("player", GameProfileArgumentType.gameProfile())
                                .then(CommandManager.argument("key", StringArgumentType.word())
                                        .then(CommandManager.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(context -> take(
                                                        context.getSource(),
                                                        CommandProfiles.single(context, "player"),
                                                        StringArgumentType.getString(context, "key"),
                                                        IntegerArgumentType.getInteger(context, "amount")
                                                )))))));
    }

    private static int gui(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        KeyGui.open(source.getPlayerOrThrow());
        return 1;
    }

    private static int listOwn(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        Map<String, Integer> keys = EconomyMod.getKeys(source.getServer()).keys(player.getUuid());
        if (keys.isEmpty()) {
            source.sendFeedback(() -> Texts.message("keys.empty"), false);
            return 0;
        }
        source.sendFeedback(() -> Texts.message("keys.header"), false);
        keys.forEach((key, amount) -> source.sendFeedback(() -> Texts.message("keys.entry", Map.of(
                "key", key,
                "amount", Integer.toString(amount)
        )), false));
        return keys.size();
    }

    private static int give(ServerCommandSource source, GameProfile profile, String keyId, int amount) {
        EconomyMod.getKeys(source.getServer()).add(profile.getId(), keyId, amount);
        String name = CommandProfiles.displayName(profile);
        source.sendFeedback(() -> Texts.message("key.give", Map.of(
                "amount", Integer.toString(amount),
                "key", keyId,
                "player", name
        )), true);
        return 1;
    }

    private static int take(ServerCommandSource source, GameProfile profile, String keyId, int amount) {
        EconomyMod.getKeys(source.getServer()).take(profile.getId(), keyId, amount);
        String name = CommandProfiles.displayName(profile);
        source.sendFeedback(() -> Texts.message("key.take", Map.of(
                "amount", Integer.toString(amount),
                "key", keyId,
                "player", name
        )), true);
        return 1;
    }
}
