package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.gui.MarketGui;
import com.seuservidor.economy.market.MarketListing;
import com.seuservidor.economy.market.MarketResult;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class MarketCommand {
    private MarketCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("market")
                .executes(context -> gui(context.getSource()))
                .then(CommandManager.literal("gui")
                        .executes(context -> gui(context.getSource())))
                .then(CommandManager.literal("listings")
                        .executes(context -> listings(context.getSource())))
                .then(CommandManager.literal("sell")
                        .then(CommandManager.argument("price", LongArgumentType.longArg(1))
                                .executes(context -> sell(
                                        context.getSource(),
                                        LongArgumentType.getLong(context, "price")
                                ))))
                .then(CommandManager.literal("cancel")
                        .then(CommandManager.argument("id", LongArgumentType.longArg(1))
                                .executes(context -> cancel(
                                        context.getSource(),
                                        LongArgumentType.getLong(context, "id")
                                ))))
                .then(CommandManager.literal("buy")
                        .then(CommandManager.argument("id", LongArgumentType.longArg(1))
                                .executes(context -> buy(
                                        context.getSource(),
                                        LongArgumentType.getLong(context, "id")
                                )))));
    }

    private static int gui(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!EconomyMod.getMarket(source.getServer()).enabled()) {
            source.sendError(Texts.message("market.disabled"));
            return 0;
        }
        MarketGui.open(source.getPlayerOrThrow());
        return 1;
    }

    private static int listings(ServerCommandSource source) {
        if (EconomyMod.getMarket(source.getServer()).listings().isEmpty()) {
            source.sendFeedback(() -> Texts.message("market.empty"), false);
            return 0;
        }
        source.sendFeedback(() -> Texts.message("market.header"), false);
        for (MarketListing listing : EconomyMod.getMarket(source.getServer()).listings()) {
            source.sendFeedback(() -> Texts.message("market.entry", Map.of(
                    "id", Long.toString(listing.id()),
                    "item", listing.stack().getName().getString(),
                    "count", Integer.toString(listing.stack().getCount()),
                    "price", MoneyFormatter.format(listing.price()),
                    "seller", listing.sellerName()
            )), false);
        }
        return EconomyMod.getMarket(source.getServer()).listings().size();
    }

    private static int sell(ServerCommandSource source, long price) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        MarketResult result = EconomyMod.getMarket(source.getServer()).sellHeldItem(player, price);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey()));
            return 0;
        }
        source.sendFeedback(() -> Texts.message("market.listed", Map.of(
                "id", Long.toString(result.listingId()),
                "price", MoneyFormatter.format(price)
        )), false);
        return 1;
    }

    private static int cancel(ServerCommandSource source, long id) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        MarketResult result = EconomyMod.getMarket(source.getServer()).cancel(player, id);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey(), Map.of("id", Long.toString(id))));
            return 0;
        }
        source.sendFeedback(() -> Texts.message("market.cancelled", Map.of("id", Long.toString(id))), false);
        return 1;
    }

    private static int buy(ServerCommandSource source, long id) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        MarketListing listing = EconomyMod.getMarket(source.getServer()).find(id).orElse(null);
        MarketResult result = EconomyMod.getMarket(source.getServer()).buy(player, id);
        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey(), Map.of("id", Long.toString(id))));
            return 0;
        }
        String itemName = listing == null ? Long.toString(id) : listing.stack().getName().getString() + " x" + listing.stack().getCount();
        long price = listing == null ? 0L : listing.price();
        source.sendFeedback(() -> Texts.message("market.bought", Map.of(
                "item", itemName,
                "price", MoneyFormatter.format(price)
        )), false);
        return 1;
    }
}
