package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.config.CleanupVoteConfig;
import com.seuservidor.economy.util.Texts;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CleanupVoteCommand {
    private static Vote activeVote;
    private static long lastCompletedMillis;
    private static boolean tickRegistered;

    private CleanupVoteCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        if (!tickRegistered) {
            tickRegistered = true;
            ServerTickEvents.END_SERVER_TICK.register(CleanupVoteCommand::tick);
        }
        dispatcher.register(CommandManager.literal("vote")
                .then(CommandManager.literal("clearitems")
                        .executes(context -> start(context.getSource(), VoteType.ITEMS)))
                .then(CommandManager.literal("clearpokemon")
                        .executes(context -> start(context.getSource(), VoteType.POKEMON)))
                .then(CommandManager.literal("yes")
                        .executes(context -> vote(context.getSource(), true)))
                .then(CommandManager.literal("no")
                        .executes(context -> vote(context.getSource(), false)))
                .then(CommandManager.literal("status")
                        .executes(context -> status(context.getSource()))));
    }

    private static void tick(MinecraftServer server) {
        if (activeVote != null) {
            finishIfExpired(server, EconomyMod.cleanupVoteConfig());
        }
    }

    private static int start(ServerCommandSource source, VoteType type) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        CleanupVoteConfig config = EconomyMod.cleanupVoteConfig();
        if (!config.enabled) {
            player.sendMessage(Texts.message("vote.disabled"), false);
            return 0;
        }
        if (type == VoteType.ITEMS && !config.allowClearItems) {
            player.sendMessage(Texts.message("vote.type_disabled"), false);
            return 0;
        }
        if (type == VoteType.POKEMON && !config.allowClearWildPokemon) {
            player.sendMessage(Texts.message("vote.type_disabled"), false);
            return 0;
        }
        finishIfExpired(player.getServer(), config);
        if (activeVote != null) {
            player.sendMessage(Texts.message("vote.active"), false);
            return 0;
        }
        int cooldown = remainingCooldownSeconds(config);
        if (cooldown > 0) {
            player.sendMessage(Texts.message("vote.cooldown", Map.of("time", formatDuration(cooldown))), false);
            return 0;
        }

        activeVote = new Vote(type, player.getName().getString(), System.currentTimeMillis() + config.durationSeconds * 1000L);
        activeVote.yes.add(player.getUuid());
        broadcast(player.getServer(), Texts.message("vote.started", Map.of(
                "player", player.getName().getString(),
                "type", type.label(),
                "seconds", Integer.toString(config.durationSeconds)
        )));
        broadcast(player.getServer(), actionButtons());
        return 1;
    }

    private static int vote(ServerCommandSource source, boolean yes) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        CleanupVoteConfig config = EconomyMod.cleanupVoteConfig();
        finishIfExpired(player.getServer(), config);
        if (activeVote == null) {
            player.sendMessage(Texts.message("vote.none"), false);
            return 0;
        }
        activeVote.yes.remove(player.getUuid());
        activeVote.no.remove(player.getUuid());
        if (yes) {
            activeVote.yes.add(player.getUuid());
        } else {
            activeVote.no.add(player.getUuid());
        }
        player.sendMessage(Texts.message(yes ? "vote.voted_yes" : "vote.voted_no"), false);
        finishIfEveryoneVoted(player.getServer(), config);
        return 1;
    }

    private static int status(ServerCommandSource source) {
        MinecraftServer server = source.getServer();
        CleanupVoteConfig config = EconomyMod.cleanupVoteConfig();
        finishIfExpired(server, config);
        if (activeVote == null) {
            source.sendFeedback(() -> Texts.message("vote.none"), false);
            return 0;
        }
        source.sendFeedback(() -> statusText(server), false);
        return 1;
    }

    private static void finishIfExpired(MinecraftServer server, CleanupVoteConfig config) {
        if (activeVote != null && System.currentTimeMillis() >= activeVote.endsAtMillis) {
            finish(server, config);
        }
    }

    private static void finishIfEveryoneVoted(MinecraftServer server, CleanupVoteConfig config) {
        if (activeVote == null) {
            return;
        }
        int online = Math.max(1, server.getCurrentPlayerCount());
        if (activeVote.yes.size() + activeVote.no.size() >= online) {
            finish(server, config);
        }
    }

    private static void finish(MinecraftServer server, CleanupVoteConfig config) {
        Vote vote = activeVote;
        activeVote = null;
        lastCompletedMillis = System.currentTimeMillis();
        int yes = vote.yes.size();
        int no = vote.no.size();
        int total = yes + no;
        boolean passed = total >= config.minimumVotes && ((double) yes / Math.max(1, total)) >= config.requiredYesRatio;
        if (!passed) {
            broadcast(server, Texts.message("vote.failed", Map.of(
                    "yes", Integer.toString(yes),
                    "no", Integer.toString(no)
            )));
            return;
        }
        int removed = vote.type == VoteType.ITEMS ? clearItems(server) : clearWildPokemon(server);
        if (config.broadcastResult) {
            broadcast(server, Texts.message("vote.passed", Map.of(
                    "type", vote.type.label(),
                    "removed", Integer.toString(removed),
                    "yes", Integer.toString(yes),
                    "no", Integer.toString(no)
            )));
        }
    }

    private static int clearItems(MinecraftServer server) {
        int removed = 0;
        for (ServerWorld world : server.getWorlds()) {
            for (Entity entity : world.iterateEntities()) {
                if (entity instanceof ItemEntity) {
                    entity.remove(Entity.RemovalReason.DISCARDED);
                    removed++;
                }
            }
        }
        return removed;
    }

    private static int clearWildPokemon(MinecraftServer server) {
        int removed = 0;
        for (ServerWorld world : server.getWorlds()) {
            for (Entity entity : world.iterateEntities()) {
                if (isClearableWildPokemon(entity)) {
                    entity.remove(Entity.RemovalReason.DISCARDED);
                    removed++;
                }
            }
        }
        return removed;
    }

    private static boolean isClearableWildPokemon(Entity entity) {
        if (!"com.cobblemon.mod.common.entity.pokemon.PokemonEntity".equals(entity.getClass().getName())) {
            return false;
        }
        try {
            Method isBattling = entity.getClass().getMethod("isBattling");
            if (Boolean.TRUE.equals(isBattling.invoke(entity))) {
                return false;
            }
            Method getPokemon = entity.getClass().getMethod("getPokemon");
            Object pokemon = getPokemon.invoke(entity);
            if (pokemon == null) {
                return false;
            }
            Method isWild = pokemon.getClass().getMethod("isWild");
            return Boolean.TRUE.equals(isWild.invoke(pokemon));
        } catch (ReflectiveOperationException exception) {
            EconomyMod.LOGGER.warn("Failed to inspect Cobblemon Pokemon entity for cleanup", exception);
            return false;
        }
    }

    private static Text statusText(MinecraftServer server) {
        long remaining = Math.max(0L, (activeVote.endsAtMillis - System.currentTimeMillis()) / 1000L);
        return Texts.message("vote.status", Map.of(
                "type", activeVote.type.label(),
                "yes", Integer.toString(activeVote.yes.size()),
                "no", Integer.toString(activeVote.no.size()),
                "seconds", Long.toString(remaining),
                "online", Integer.toString(server.getCurrentPlayerCount())
        ));
    }

    private static Text actionButtons() {
        Text yes = Text.literal("[SIM]").formatted(Formatting.GREEN, Formatting.BOLD)
                .styled(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/vote yes"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Votar sim"))));
        Text no = Text.literal("[NAO]").formatted(Formatting.RED, Formatting.BOLD)
                .styled(style -> style
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/vote no"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Votar nao"))));
        return Text.empty().append(yes).append(Text.literal(" ")).append(no);
    }

    private static void broadcast(MinecraftServer server, Text text) {
        server.getPlayerManager().broadcast(text, false);
    }

    private static int remainingCooldownSeconds(CleanupVoteConfig config) {
        if (config.cooldownSeconds <= 0 || lastCompletedMillis <= 0L) {
            return 0;
        }
        long remaining = config.cooldownSeconds * 1000L - (System.currentTimeMillis() - lastCompletedMillis);
        return remaining <= 0L ? 0 : (int) Math.ceil(remaining / 1000.0D);
    }

    private static String formatDuration(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return minutes > 0 ? minutes + "m " + secs + "s" : secs + "s";
    }

    private enum VoteType {
        ITEMS("items"),
        POKEMON("pokemon");

        private final String label;

        VoteType(String label) {
            this.label = label;
        }

        private String label() {
            return label;
        }
    }

    private static final class Vote {
        private final VoteType type;
        private final String starterName;
        private final long endsAtMillis;
        private final Set<UUID> yes = new HashSet<>();
        private final Set<UUID> no = new HashSet<>();

        private Vote(VoteType type, String starterName, long endsAtMillis) {
            this.type = type;
            this.starterName = starterName;
            this.endsAtMillis = endsAtMillis;
        }
    }
}
