package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.gui.QuestGui;
import com.seuservidor.economy.quest.QuestDefinition;
import com.seuservidor.economy.quest.QuestProgress;
import com.seuservidor.economy.quest.QuestResult;
import com.seuservidor.economy.quest.QuestReward;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class QuestCommand {
    private QuestCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("quest")
                .executes(context -> gui(context.getSource()))
                .then(CommandManager.literal("list")
                        .executes(context -> list(context.getSource())))
                .then(CommandManager.literal("gui")
                        .executes(context -> gui(context.getSource())))
                .then(CommandManager.literal("claim")
                        .then(CommandManager.argument("id", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(
                                        EconomyMod.questConfig().quests.stream().map(QuestDefinition::id).toList(),
                                        builder
                                ))
                                .executes(context -> claim(
                                        context.getSource(),
                                        StringArgumentType.getString(context, "id")
                                )))));
    }

    private static int gui(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!EconomyMod.getQuests(source.getServer()).enabled()) {
            source.sendError(Texts.message("quest.disabled"));
            return 0;
        }
        QuestGui.open(source.getPlayerOrThrow());
        return 1;
    }

    private static int list(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!EconomyMod.getQuests(source.getServer()).enabled()) {
            source.sendError(Texts.message("quest.disabled"));
            return 0;
        }
        if (EconomyMod.getQuests(source.getServer()).quests().isEmpty()) {
            source.sendFeedback(() -> Texts.message("quest.empty"), false);
            return 0;
        }

        ServerPlayerEntity player = source.getPlayerOrThrow();
        source.sendFeedback(() -> Texts.message("quest.header"), false);
        for (QuestDefinition quest : EconomyMod.getQuests(source.getServer()).quests()) {
            QuestProgress progress = EconomyMod.getQuests(source.getServer()).progress(player.getUuid(), quest);
            QuestReward reward = quest.reward();
            String itemReward = reward != null && reward.hasItemReward()
                    ? reward.itemCount() + "x " + reward.itemId()
                    : "-";
            String coins = reward == null ? "0" : MoneyFormatter.format(Math.max(0L, reward.coins()));
            source.sendFeedback(() -> Texts.message("quest.entry", Map.of(
                    "id", quest.id(),
                    "title", quest.title(),
                    "progress", Integer.toString(progress.progress()),
                    "goal", Integer.toString(progress.goal()),
                    "coins", coins,
                    "itemReward", itemReward
            )), false);
        }
        return EconomyMod.getQuests(source.getServer()).quests().size();
    }

    private static int claim(ServerCommandSource source, String id) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!EconomyMod.getQuests(source.getServer()).enabled()) {
            source.sendError(Texts.message("quest.disabled"));
            return 0;
        }

        ServerPlayerEntity player = source.getPlayerOrThrow();
        QuestDefinition quest = EconomyMod.getQuests(source.getServer()).find(id).orElse(null);
        if (quest == null) {
            source.sendError(Texts.message("quest.unknown", Map.of("id", id)));
            return 0;
        }

        QuestResult result = EconomyMod.getQuests(source.getServer()).claim(player, quest);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey(), Map.of("id", id)));
            return 0;
        }

        source.sendFeedback(() -> Texts.message(result.messageKey(), Map.of(
                "title", quest.title(),
                "balance", MoneyFormatter.format(result.resultingBalance())
        )), false);
        return 1;
    }
}
