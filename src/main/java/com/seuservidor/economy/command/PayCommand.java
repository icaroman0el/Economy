package com.seuservidor.economy.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.argument.GameProfileArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class PayCommand {
    private PayCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("pay")
                .then(CommandManager.argument("player", GameProfileArgumentType.gameProfile())
                        .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                                .executes(context -> execute(
                                        context.getSource(),
                                        CommandProfiles.single(context, "player"),
                                        LongArgumentType.getLong(context, "amount")
                                )))));
    }

    private static int execute(ServerCommandSource source, GameProfile targetProfile, long amount) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity sender = source.getPlayerOrThrow();
        String targetName = CommandProfiles.displayName(targetProfile);

        TransactionResult result = EconomyMod.getEconomy(source.getServer()).transfer(
                sender.getUuid(),
                sender.getName().getString(),
                targetProfile.getId(),
                targetName,
                amount
        );

        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey()));
            return 0;
        }

        source.sendFeedback(() -> Texts.message("pay.sent", Map.of(
                "amount", MoneyFormatter.format(amount),
                "player", targetName
        )), false);

        ServerPlayerEntity targetPlayer = source.getServer().getPlayerManager().getPlayer(targetProfile.getId());
        if (targetPlayer != null) {
            targetPlayer.sendMessage(Texts.message("pay.received", Map.of(
                    "amount", MoneyFormatter.format(amount),
                    "player", sender.getName().getString()
            )), false);
        }

        return 1;
    }
}
