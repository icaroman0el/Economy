package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.TeleportConfig;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TeleportRequestCommand {
    private static final Map<UUID, Request> REQUESTS_BY_TARGET = new HashMap<>();
    private static final Map<UUID, Long> LAST_REQUEST_MILLIS = new HashMap<>();

    private TeleportRequestCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("tpa")
                .then(CommandManager.literal("accept")
                        .executes(context -> accept(context.getSource())))
                .then(CommandManager.literal("decline")
                        .executes(context -> decline(context.getSource())))
                .then(CommandManager.argument("player", EntityArgumentType.player())
                        .executes(context -> request(
                                context.getSource(),
                                EntityArgumentType.getPlayer(context, "player")
                        ))));
        dispatcher.register(CommandManager.literal("tpaccept")
                .executes(context -> accept(context.getSource())));
        dispatcher.register(CommandManager.literal("tpdeny")
                .executes(context -> decline(context.getSource())));
    }

    private static int request(ServerCommandSource source, ServerPlayerEntity target) {
        ServerPlayerEntity requester = source.getPlayer();
        if (requester == null) {
            return 0;
        }
        TeleportConfig config = EconomyMod.teleportConfig();
        if (!config.tpaEnabled) {
            requester.sendMessage(Texts.message("tpa.disabled"), false);
            return 0;
        }
        if (requester.getUuid().equals(target.getUuid())) {
            requester.sendMessage(Texts.message("tpa.self"), false);
            return 0;
        }

        int cooldown = remainingCooldownSeconds(requester, config);
        if (cooldown > 0) {
            requester.sendMessage(Texts.message("tpa.cooldown", Map.of("seconds", Integer.toString(cooldown))), false);
            return 0;
        }

        REQUESTS_BY_TARGET.put(target.getUuid(), new Request(requester.getUuid(), requester.getName().getString(), System.currentTimeMillis()));
        LAST_REQUEST_MILLIS.put(requester.getUuid(), System.currentTimeMillis());
        requester.sendMessage(Texts.message("tpa.sent", Map.of("player", target.getName().getString())), false);

        target.sendMessage(Texts.message("tpa.received", Map.of("player", requester.getName().getString())), false);
        target.sendMessage(actionButtons(), false);
        return 1;
    }

    private static int accept(ServerCommandSource source) {
        ServerPlayerEntity target = source.getPlayer();
        if (target == null) {
            return 0;
        }
        Request request = REQUESTS_BY_TARGET.remove(target.getUuid());
        if (request == null) {
            target.sendMessage(Texts.message("tpa.no_request"), false);
            return 0;
        }
        TeleportConfig config = EconomyMod.teleportConfig();
        if (expired(request, config)) {
            target.sendMessage(Texts.message("tpa.expired"), false);
            return 0;
        }

        ServerPlayerEntity requester = target.getServer().getPlayerManager().getPlayer(request.requesterUuid);
        if (requester == null) {
            target.sendMessage(Texts.message("tpa.expired"), false);
            return 0;
        }
        if (!config.tpaAllowCrossDimension && requester.getWorld() != target.getWorld()) {
            target.sendMessage(Texts.message("tpa.cross_dimension_blocked"), false);
            return 0;
        }
        if (config.tpaPrice > 0L) {
            TransactionResult payment = EconomyMod.getEconomy(target.getServer()).withdraw(
                    requester.getUuid(),
                    requester.getName().getString(),
                    config.tpaPrice,
                    TransactionType.TELEPORT_REQUEST
            );
            if (!payment.success()) {
                requester.sendMessage(Texts.message(payment.messageKey()), false);
                target.sendMessage(Texts.message(payment.messageKey()), false);
                return 0;
            }
            requester.sendMessage(Text.literal("Teleport cost: " + MoneyFormatter.format(config.tpaPrice) + " " + EconomyMod.economyConfig().currencyName
                    + ". Balance: " + MoneyFormatter.format(payment.resultingBalance()) + " " + EconomyMod.economyConfig().currencyName + ".").formatted(Formatting.YELLOW), false);
        }

        requester.teleport(target.getServerWorld(), target.getX(), target.getY(), target.getZ(), target.getYaw(), target.getPitch());
        target.sendMessage(Texts.message("tpa.accepted", Map.of("player", requester.getName().getString())), false);
        requester.sendMessage(Texts.message("tpa.teleported", Map.of("player", target.getName().getString())), false);
        return 1;
    }

    private static int decline(ServerCommandSource source) {
        ServerPlayerEntity target = source.getPlayer();
        if (target == null) {
            return 0;
        }
        Request request = REQUESTS_BY_TARGET.remove(target.getUuid());
        if (request == null) {
            target.sendMessage(Texts.message("tpa.no_request"), false);
            return 0;
        }
        target.sendMessage(Texts.message("tpa.declined"), false);
        ServerPlayerEntity requester = target.getServer().getPlayerManager().getPlayer(request.requesterUuid);
        if (requester != null) {
            requester.sendMessage(Texts.message("tpa.declined_notify", Map.of("player", target.getName().getString())), false);
        }
        return 1;
    }

    private static Text actionButtons() {
        Text accept = Text.literal("[ACEITAR]").formatted(Formatting.GREEN, Formatting.BOLD)
                .styled(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpa accept"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Aceitar teleporte"))));
        Text decline = Text.literal("[RECUSAR]").formatted(Formatting.RED, Formatting.BOLD)
                .styled(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpa decline"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Recusar teleporte"))));
        return Text.empty().append(accept).append(Text.literal(" ")).append(decline);
    }

    private static boolean expired(Request request, TeleportConfig config) {
        return System.currentTimeMillis() - request.createdAtMillis > config.tpaRequestExpirySeconds * 1000L;
    }

    private static int remainingCooldownSeconds(ServerPlayerEntity player, TeleportConfig config) {
        if (config.tpaCooldownSeconds <= 0) {
            return 0;
        }
        Long last = LAST_REQUEST_MILLIS.get(player.getUuid());
        if (last == null) {
            return 0;
        }
        long remaining = config.tpaCooldownSeconds * 1000L - (System.currentTimeMillis() - last);
        return remaining <= 0L ? 0 : (int) Math.ceil(remaining / 1000.0D);
    }

    private record Request(UUID requesterUuid, String requesterName, long createdAtMillis) {
    }
}
