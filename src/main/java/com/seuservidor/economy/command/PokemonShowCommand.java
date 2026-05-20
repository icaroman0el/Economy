package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.seuservidor.economy.cobblemon.CobblemonIntegration;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PokemonShowCommand {
    private PokemonShowCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("pokeshow")
                .then(CommandManager.argument("slot", IntegerArgumentType.integer(1, 6))
                        .executes(context -> show(
                                context.getSource(),
                                IntegerArgumentType.getInteger(context, "slot")
                        ))));
    }

    private static int show(ServerCommandSource source, int displaySlot) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Texts.message("pokeshow.cobblemon_required"));
            return 0;
        }
        return CobblemonIntegration.showPokemon(player, displaySlot - 1);
    }
}
