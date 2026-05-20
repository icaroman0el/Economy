package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.gui.CrateGui;
import com.seuservidor.economy.keys.CrateDefinition;
import com.seuservidor.economy.keys.CrateOpenResult;
import com.seuservidor.economy.keys.CrateReward;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.stream.Collectors;

public final class CrateCommand {
    private CrateCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("crate")
                .executes(context -> gui(context.getSource()))
                .then(CommandManager.literal("gui")
                        .executes(context -> gui(context.getSource())))
                .then(CommandManager.literal("list")
                        .executes(context -> list(context.getSource())))
                .then(CommandManager.literal("open")
                        .then(CommandManager.argument("id", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(
                                        EconomyMod.keysConfig().crates.stream().map(CrateDefinition::id).toList(),
                                        builder
                                ))
                                .executes(context -> open(
                                        context.getSource(),
                                        StringArgumentType.getString(context, "id")
                                )))));
    }

    private static int gui(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!EconomyMod.getCrates(source.getServer()).enabled()) {
            source.sendError(Texts.message("crate.disabled"));
            return 0;
        }
        CrateGui.open(source.getPlayerOrThrow());
        return 1;
    }

    private static int list(ServerCommandSource source) {
        if (!EconomyMod.getCrates(source.getServer()).enabled()) {
            source.sendError(Texts.message("crate.disabled"));
            return 0;
        }
        if (EconomyMod.getCrates(source.getServer()).crates().isEmpty()) {
            source.sendFeedback(() -> Texts.message("crate.empty"), false);
            return 0;
        }
        source.sendFeedback(() -> Texts.message("crate.header"), false);
        for (CrateDefinition crate : EconomyMod.getCrates(source.getServer()).crates()) {
            source.sendFeedback(() -> Texts.message("crate.entry", Map.of(
                    "id", crate.id(),
                    "title", crate.title(),
                    "key", crate.keyId(),
                    "rewards", rewardSummary(crate)
            )), false);
        }
        return EconomyMod.getCrates(source.getServer()).crates().size();
    }

    private static int open(ServerCommandSource source, String id) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        CrateDefinition crate = EconomyMod.getCrates(source.getServer()).find(id).orElse(null);
        if (crate == null) {
            source.sendError(Texts.message("crate.unknown", Map.of("id", id)));
            return 0;
        }
        CrateOpenResult result = EconomyMod.getCrates(source.getServer()).open(player, crate);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey(), Map.of("id", id, "key", crate.keyId())));
            return 0;
        }
        source.sendFeedback(() -> Texts.message("crate.opened", Map.of(
                "crate", crate.title(),
                "reward", result.reward().title()
        )), false);
        return 1;
    }

    private static String rewardSummary(CrateDefinition crate) {
        return crate.rewards().stream()
                .map(CrateCommand::rewardLabel)
                .collect(Collectors.joining(", "));
    }

    private static String rewardLabel(CrateReward reward) {
        if (reward.coins() > 0) {
            return MoneyFormatter.format(reward.coins()) + " coins";
        }
        return reward.itemCount() + "x " + reward.itemId();
    }
}
