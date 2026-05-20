package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class BalanceCommand {
    private BalanceCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("bal").executes(context -> execute(context.getSource())));
        dispatcher.register(CommandManager.literal("balance").executes(context -> execute(context.getSource())));
    }

    private static int execute(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        long balance = EconomyMod.getEconomy(source.getServer()).getBalance(player.getUuid(), player.getName().getString());
        source.sendFeedback(() -> Texts.message("balance.self", Map.of(
                "balance", MoneyFormatter.format(balance)
        )), false);
        return 1;
    }
}
