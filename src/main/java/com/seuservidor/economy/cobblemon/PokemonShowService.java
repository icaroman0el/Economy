package com.seuservidor.economy.cobblemon;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.PokemonDisplayConfig;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PokemonShowService {
    private static final Map<UUID, Long> LAST_USE_MILLIS = new HashMap<>();

    private PokemonShowService() {
    }

    public static int show(ServerPlayerEntity player, int partySlot) {
        PokemonDisplayConfig config = EconomyMod.pokemonDisplayConfig();
        if (!config.enabled) {
            player.sendMessage(Texts.message("pokeshow.disabled"), false);
            return 0;
        }
        if (partySlot < 0 || partySlot >= 6) {
            player.sendMessage(Texts.message("pokeshow.invalid_slot"), false);
            return 0;
        }
        int remaining = remainingCooldownSeconds(player, config);
        if (remaining > 0) {
            player.sendMessage(Texts.message("pokeshow.cooldown", Map.of("seconds", Integer.toString(remaining))), false);
            return 0;
        }

        Pokemon pokemon = PokemonServiceActions.partyPokemon(player, partySlot);
        if (pokemon == null) {
            player.sendMessage(Texts.message("pokeshow.empty_slot"), false);
            return 0;
        }

        if (config.price > 0L) {
            TransactionResult payment = EconomyMod.getEconomy(player.getServer()).withdraw(
                    player.getUuid(),
                    player.getName().getString(),
                    config.price,
                    TransactionType.POKEMON_SHOW
            );
            if (!payment.success()) {
                player.sendMessage(Texts.message(payment.messageKey()), false);
                return 0;
            }
            player.sendMessage(Texts.message("pokeshow.paid", Map.of(
                    "price", MoneyFormatter.format(config.price),
                    "balance", MoneyFormatter.format(payment.resultingBalance())
            )), false);
        }

        LAST_USE_MILLIS.put(player.getUuid(), System.currentTimeMillis());
        broadcast(player, PokemonPreviewFormatter.format(pokemon, config), config);
        return 1;
    }

    private static int remainingCooldownSeconds(ServerPlayerEntity player, PokemonDisplayConfig config) {
        if (config.cooldownSeconds <= 0) {
            return 0;
        }
        Long last = LAST_USE_MILLIS.get(player.getUuid());
        if (last == null) {
            return 0;
        }
        long elapsedMillis = System.currentTimeMillis() - last;
        long cooldownMillis = config.cooldownSeconds * 1000L;
        if (elapsedMillis >= cooldownMillis) {
            return 0;
        }
        return (int) Math.ceil((cooldownMillis - elapsedMillis) / 1000.0D);
    }

    private static void broadcast(ServerPlayerEntity player, List<Text> lines, PokemonDisplayConfig config) {
        List<ServerPlayerEntity> targets = targets(player, config);
        Text header = Texts.message("pokeshow.header", Map.of("player", player.getName().getString())).copy().formatted(Formatting.YELLOW);
        for (ServerPlayerEntity target : targets) {
            target.sendMessage(header, false);
            for (Text line : lines) {
                target.sendMessage(line, false);
            }
        }
    }

    private static List<ServerPlayerEntity> targets(ServerPlayerEntity player, PokemonDisplayConfig config) {
        if ("self".equalsIgnoreCase(config.audience)) {
            return List.of(player);
        }
        if ("global".equalsIgnoreCase(config.audience)) {
            return player.getServer().getPlayerManager().getPlayerList();
        }

        double maxDistanceSquared = config.nearbyRadius * config.nearbyRadius;
        return player.getServer().getPlayerManager().getPlayerList().stream()
                .filter(candidate -> candidate.getWorld() == player.getWorld())
                .filter(candidate -> candidate.squaredDistanceTo(player) <= maxDistanceSquared)
                .toList();
    }
}
