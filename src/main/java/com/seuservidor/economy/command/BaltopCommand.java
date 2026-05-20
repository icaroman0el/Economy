package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.BalanceEntry;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import java.util.List;
import java.util.Map;

public final class BaltopCommand {
    private static final int LIMIT = 10;

    private BaltopCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("baltop").executes(context -> execute(context.getSource())));
    }

    private static int execute(ServerCommandSource source) {
        List<BalanceEntry> entries = EconomyMod.getEconomy(source.getServer()).getTopBalances(LIMIT);
        if (entries.isEmpty()) {
            source.sendFeedback(() -> Texts.message("baltop.empty"), false);
            return 0;
        }

        source.sendFeedback(() -> Texts.message("baltop.header"), false);
        for (int index = 0; index < entries.size(); index++) {
            BalanceEntry entry = entries.get(index);
            int position = index + 1;
            source.sendFeedback(() -> Texts.message("baltop.entry", Map.of(
                    "position", Integer.toString(position),
                    "player", entry.name(),
                    "balance", MoneyFormatter.format(entry.balance())
            )), false);
        }

        return entries.size();
    }
}
