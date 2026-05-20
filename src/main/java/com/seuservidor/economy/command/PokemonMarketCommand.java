package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.seuservidor.economy.cobblemon.CobblemonIntegration;
import com.seuservidor.economy.gui.PokemonMarketGui;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PokemonMarketCommand {
    private PokemonMarketCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("pmarket")
                .executes(context -> gui(context.getSource()))
                .then(CommandManager.literal("gui")
                        .executes(context -> gui(context.getSource())))
                .then(CommandManager.literal("list")
                        .executes(context -> list(context.getSource())))
                .then(CommandManager.literal("sell")
                        .then(CommandManager.argument("slot", IntegerArgumentType.integer(1, 6))
                                .then(CommandManager.argument("price", LongArgumentType.longArg(1))
                                        .executes(context -> sell(
                                                context.getSource(),
                                                IntegerArgumentType.getInteger(context, "slot"),
                                                LongArgumentType.getLong(context, "price")
                                        )))))
                .then(CommandManager.literal("buy")
                        .then(CommandManager.argument("id", LongArgumentType.longArg(1))
                                .executes(context -> buy(context.getSource(), LongArgumentType.getLong(context, "id")))))
                .then(CommandManager.literal("cancel")
                        .then(CommandManager.argument("id", LongArgumentType.longArg(1))
                                .executes(context -> cancel(context.getSource(), LongArgumentType.getLong(context, "id")))))
                .then(CommandManager.literal("preview")
                        .then(CommandManager.argument("id", LongArgumentType.longArg(1))
                                .executes(context -> preview(context.getSource(), LongArgumentType.getLong(context, "id"))))));
    }

    private static int list(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Texts.message("pmarket.cobblemon_required"));
            return 0;
        }
        return CobblemonIntegration.pokemonMarketList(player);
    }

    private static int gui(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Texts.message("pmarket.cobblemon_required"));
            return 0;
        }
        if (!CobblemonIntegration.active()) {
            player.sendMessage(Texts.message("pmarket.cobblemon_required"), false);
            return 0;
        }
        if (!com.seuservidor.economy.EconomyMod.pokemonMarketConfig().enabled) {
            player.sendMessage(Texts.message("pmarket.disabled"), false);
            return 0;
        }
        PokemonMarketGui.open(player);
        return 1;
    }

    private static int sell(ServerCommandSource source, int displaySlot, long price) {
        ServerPlayerEntity player = source.getPlayer();
        return player == null ? 0 : CobblemonIntegration.pokemonMarketSell(player, displaySlot - 1, price);
    }

    private static int buy(ServerCommandSource source, long id) {
        ServerPlayerEntity player = source.getPlayer();
        return player == null ? 0 : CobblemonIntegration.pokemonMarketBuy(player, id);
    }

    private static int cancel(ServerCommandSource source, long id) {
        ServerPlayerEntity player = source.getPlayer();
        return player == null ? 0 : CobblemonIntegration.pokemonMarketCancel(player, id);
    }

    private static int preview(ServerCommandSource source, long id) {
        ServerPlayerEntity player = source.getPlayer();
        return player == null ? 0 : CobblemonIntegration.pokemonMarketPreview(player, id);
    }
}
