package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.gui.ShopGui;
import com.seuservidor.economy.shop.ShopEntry;
import com.seuservidor.economy.shop.ShopPurchaseResult;
import com.seuservidor.economy.util.ItemStackCodec;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.CommandSource;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class ShopCommand {
    private ShopCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("shop")
                .executes(context -> gui(context.getSource()))
                .then(CommandManager.literal("list")
                        .executes(context -> list(context.getSource())))
                .then(CommandManager.literal("gui")
                        .executes(context -> gui(context.getSource())))
                .then(CommandManager.literal("buy")
                        .then(CommandManager.argument("id", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(EconomyMod.shopRegistry().ids(), builder))
                                .executes(context -> buy(context.getSource(), StringArgumentType.getString(context, "id"), 1))
                                .then(CommandManager.argument("quantity", IntegerArgumentType.integer(1))
                                        .executes(context -> buy(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "id"),
                                                IntegerArgumentType.getInteger(context, "quantity")
                                        )))))
                .then(CommandManager.literal("sell")
                        .then(CommandManager.argument("id", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(EconomyMod.shopRegistry().ids(), builder))
                                .executes(context -> sell(context.getSource(), StringArgumentType.getString(context, "id"), 1))
                                .then(CommandManager.argument("quantity", IntegerArgumentType.integer(1))
                                        .executes(context -> sell(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "id"),
                                                IntegerArgumentType.getInteger(context, "quantity")
                                        ))))));
    }

    private static int gui(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!EconomyMod.shopRegistry().enabled()) {
            source.sendError(Texts.message("shop.disabled"));
            return 0;
        }
        ShopGui.open(source.getPlayerOrThrow());
        return 1;
    }

    private static int list(ServerCommandSource source) {
        if (!EconomyMod.shopRegistry().enabled()) {
            source.sendError(Texts.message("shop.disabled"));
            return 0;
        }
        if (EconomyMod.shopRegistry().entries().isEmpty()) {
            source.sendFeedback(() -> Texts.message("shop.empty"), false);
            return 0;
        }

        source.sendFeedback(() -> Texts.message("shop.header"), false);
        int visible = 0;
        for (ShopEntry entry : EconomyMod.shopRegistry().entries()) {
            Item item = ItemStackCodec.resolveItem(entry.itemId()).orElse(null);
            if (item == null) {
                continue;
            }
            visible++;
            String itemName = Registries.ITEM.getId(item).toString();
            source.sendFeedback(() -> Texts.message("shop.entry", Map.of(
                    "id", entry.id(),
                    "item", itemName,
                    "buyPrice", entry.canBuy() ? MoneyFormatter.format(entry.buyPrice()) : "-",
                    "sellPrice", entry.canSell() ? MoneyFormatter.format(entry.sellPrice()) : "-"
            )), false);
        }

        if (visible == 0) {
            source.sendFeedback(() -> Texts.message("shop.empty"), false);
        }
        return visible;
    }

    private static int buy(ServerCommandSource source, String id, int quantity) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return transact(source, id, quantity, true);
    }

    private static int sell(ServerCommandSource source, String id, int quantity) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return transact(source, id, quantity, false);
    }

    private static int transact(ServerCommandSource source, String id, int quantity, boolean buy) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!EconomyMod.shopRegistry().enabled()) {
            source.sendError(Texts.message("shop.disabled"));
            return 0;
        }

        ServerPlayerEntity player = source.getPlayerOrThrow();
        ShopEntry entry = EconomyMod.shopRegistry().get(id).orElse(null);
        if (entry == null) {
            source.sendError(Texts.message("shop.unknown", Map.of("id", id)));
            return 0;
        }

        Item item = ItemStackCodec.resolveItem(entry.itemId()).orElse(null);
        String itemName = item == null ? entry.itemId() : Registries.ITEM.getId(item).toString();
        ShopPurchaseResult result = buy
                ? EconomyMod.getShop(source.getServer()).buy(player, entry, quantity)
                : EconomyMod.getShop(source.getServer()).sell(player, entry, quantity);

        if (!result.success()) {
            source.sendError(Texts.message(result.messageKey(), Map.of("id", id)));
            return 0;
        }

        if (!buy) {
            EconomyMod.getQuests(source.getServer()).onShopSell(player, entry, quantity);
        }

        source.sendFeedback(() -> Texts.message(result.messageKey(), Map.of(
                "quantity", Integer.toString(quantity),
                "item", itemName,
                "price", MoneyFormatter.format(result.price()),
                "balance", MoneyFormatter.format(result.resultingBalance())
        )), false);
        return 1;
    }
}
