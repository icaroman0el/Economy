package com.seuservidor.economy.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.cobblemon.CobblemonIntegration;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.PermissionChecks;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.argument.GameProfileArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import java.util.Map;

public final class EcoAdminCommand {
    private EcoAdminCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("eco")
                .requires(PermissionChecks::canUseAdminCommands)
                .then(CommandManager.literal("give")
                        .then(CommandManager.argument("player", GameProfileArgumentType.gameProfile())
                                .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                                        .executes(context -> give(
                                                context.getSource(),
                                                CommandProfiles.single(context, "player"),
                                                LongArgumentType.getLong(context, "amount")
                                        )))))
                .then(CommandManager.literal("take")
                        .then(CommandManager.argument("player", GameProfileArgumentType.gameProfile())
                                .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                                        .executes(context -> take(
                                                context.getSource(),
                                                CommandProfiles.single(context, "player"),
                                                LongArgumentType.getLong(context, "amount")
                                        )))))
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("player", GameProfileArgumentType.gameProfile())
                                .then(CommandManager.argument("amount", LongArgumentType.longArg(0))
                                        .executes(context -> set(
                                                context.getSource(),
                                                CommandProfiles.single(context, "player"),
                                                LongArgumentType.getLong(context, "amount")
                                        )))))
                .then(CommandManager.literal("cobblemon")
                        .executes(context -> cobblemonStatus(context.getSource())))
                .then(CommandManager.literal("reload")
                        .executes(context -> reload(context.getSource()))));
    }

    private static int give(ServerCommandSource source, GameProfile profile, long amount) {
        String name = CommandProfiles.displayName(profile);
        TransactionResult result = EconomyMod.getEconomy(source.getServer()).deposit(profile.getId(), name, amount, TransactionType.ADMIN_GIVE);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey()));
            return 0;
        }

        source.sendFeedback(() -> Texts.message("eco.give", Map.of(
                "amount", MoneyFormatter.format(amount),
                "player", name,
                "balance", MoneyFormatter.format(result.resultingBalance())
        )), true);
        return 1;
    }

    private static int take(ServerCommandSource source, GameProfile profile, long amount) {
        String name = CommandProfiles.displayName(profile);
        TransactionResult result = EconomyMod.getEconomy(source.getServer()).withdraw(profile.getId(), name, amount, TransactionType.ADMIN_TAKE);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey()));
            return 0;
        }

        source.sendFeedback(() -> Texts.message("eco.take", Map.of(
                "amount", MoneyFormatter.format(amount),
                "player", name,
                "balance", MoneyFormatter.format(result.resultingBalance())
        )), true);
        return 1;
    }

    private static int set(ServerCommandSource source, GameProfile profile, long amount) {
        String name = CommandProfiles.displayName(profile);
        TransactionResult result = EconomyMod.getEconomy(source.getServer()).setBalance(profile.getId(), name, amount);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey()));
            return 0;
        }

        source.sendFeedback(() -> Texts.message("eco.set", Map.of(
                "player", name,
                "balance", MoneyFormatter.format(result.resultingBalance())
        )), true);
        return 1;
    }

    private static int cobblemonStatus(ServerCommandSource source) {
        source.sendFeedback(() -> Texts.message(CobblemonIntegration.active() ? "cobblemon.enabled" : "cobblemon.disabled"), false);
        return CobblemonIntegration.active() ? 1 : 0;
    }

    private static int reload(ServerCommandSource source) {
        EconomyMod.reloadConfigs(source.getServer());
        source.sendFeedback(() -> Texts.message("eco.reload"), true);
        return 1;
    }
}
