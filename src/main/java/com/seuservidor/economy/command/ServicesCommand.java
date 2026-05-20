package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.cobblemon.CobblemonIntegration;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ServicesCommand {
    private ServicesCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("services")
                .executes(context -> open(context.getSource()))
                .then(CommandManager.literal("heal")
                        .executes(context -> heal(context.getSource())))
                .then(CommandManager.literal("ivs")
                        .executes(context -> openIvs(context.getSource())))
                .then(CommandManager.literal("evs")
                        .executes(context -> openEvs(context.getSource()))));
        dispatcher.register(CommandManager.literal("service")
                .executes(context -> open(context.getSource())));
    }

    private static int open(ServerCommandSource source) {
        ServerPlayerEntity player = requirePlayer(source);
        if (player == null) {
            return 0;
        }
        if (!EconomyMod.servicesConfig().enabled) {
            player.sendMessage(Texts.message("services.disabled"), false);
            return 0;
        }
        if (!CobblemonIntegration.active()) {
            player.sendMessage(Texts.message("services.cobblemon_required"), false);
            return 0;
        }
        return CobblemonIntegration.openServices(player);
    }

    private static int heal(ServerCommandSource source) {
        ServerPlayerEntity player = requirePlayer(source);
        return player == null ? 0 : CobblemonIntegration.healParty(player);
    }

    private static int openIvs(ServerCommandSource source) {
        ServerPlayerEntity player = requirePlayer(source);
        if (player == null) {
            return 0;
        }
        return CobblemonIntegration.openIvs(player);
    }

    private static int openEvs(ServerCommandSource source) {
        ServerPlayerEntity player = requirePlayer(source);
        if (player == null) {
            return 0;
        }
        return CobblemonIntegration.openEvs(player);
    }

    private static ServerPlayerEntity requirePlayer(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Texts.message("services.cobblemon_required"));
        }
        return player;
    }
}
