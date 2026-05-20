package com.seuservidor.economy.cobblemon;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.PokemonStats;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.ServicesConfig;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Map;

public final class PokemonServiceActions {
    private static final List<Stats> DISPLAY_STATS = List.of(
            Stats.HP,
            Stats.ATTACK,
            Stats.DEFENCE,
            Stats.SPECIAL_ATTACK,
            Stats.SPECIAL_DEFENCE,
            Stats.SPEED
    );

    private PokemonServiceActions() {
    }

    public static int healParty(ServerPlayerEntity player) {
        ServicesConfig.ServiceEntry service = EconomyMod.servicesConfig().healParty;
        if (!canUse(player, service)) {
            return 0;
        }

        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(player);
        if (party == null || party.isEmpty()) {
            player.sendMessage(Texts.message("services.no_pokemon"), false);
            return 0;
        }

        TransactionResult payment = pay(player, service.price);
        if (!payment.success()) {
            player.sendMessage(Texts.message(payment.messageKey()), false);
            return 0;
        }

        party.heal();
        party.sendTo(player);
        player.sendMessage(Texts.message("services.heal_success", Map.of(
                "price", MoneyFormatter.format(service.price),
                "balance", MoneyFormatter.format(payment.resultingBalance())
        )), false);
        return 1;
    }

    public static int viewIvs(ServerPlayerEntity player, int slot) {
        ServicesConfig.ServiceEntry service = EconomyMod.servicesConfig().viewIvs;
        if (!canUse(player, service)) {
            return 0;
        }
        return showStats(player, slot, service, true);
    }

    public static int viewEvs(ServerPlayerEntity player, int slot) {
        ServicesConfig.ServiceEntry service = EconomyMod.servicesConfig().viewEvs;
        if (!canUse(player, service)) {
            return 0;
        }
        return showStats(player, slot, service, false);
    }

    public static Pokemon partyPokemon(ServerPlayerEntity player, int slot) {
        if (!CobblemonIntegration.active() || slot < 0 || slot >= 6) {
            return null;
        }
        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(player);
        return party == null ? null : party.get(slot);
    }

    private static int showStats(ServerPlayerEntity player, int slot, ServicesConfig.ServiceEntry service, boolean ivs) {
        Pokemon pokemon = partyPokemon(player, slot);
        if (pokemon == null) {
            player.sendMessage(Texts.message("services.no_pokemon"), false);
            return 0;
        }

        TransactionResult payment = pay(player, service.price);
        if (!payment.success()) {
            player.sendMessage(Texts.message(payment.messageKey()), false);
            return 0;
        }

        player.sendMessage(Texts.message("services.view_paid", Map.of(
                "price", MoneyFormatter.format(service.price),
                "balance", MoneyFormatter.format(payment.resultingBalance())
        )), false);

        PokemonStats stats = ivs ? pokemon.getIvs() : pokemon.getEvs();
        String label = ivs ? "IVs" : "EVs";
        player.sendMessage(Text.literal(label + " - " + pokemon.getSpecies().getTranslatedName().getString() + " Lv." + pokemon.getLevel()).formatted(Formatting.GOLD), false);
        for (Stats stat : DISPLAY_STATS) {
            player.sendMessage(Text.literal(stat.getDisplayName().getString() + ": " + stats.getOrDefault(stat)).formatted(Formatting.YELLOW), false);
        }
        player.closeHandledScreen();
        return 1;
    }

    private static boolean canUse(ServerPlayerEntity player, ServicesConfig.ServiceEntry service) {
        if (!EconomyMod.servicesConfig().enabled) {
            player.sendMessage(Texts.message("services.disabled"), false);
            return false;
        }
        if (!CobblemonIntegration.active()) {
            player.sendMessage(Texts.message("services.cobblemon_required"), false);
            return false;
        }
        if (service == null || !service.enabled) {
            player.sendMessage(Texts.message("services.unavailable"), false);
            return false;
        }
        return true;
    }

    private static TransactionResult pay(ServerPlayerEntity player, long price) {
        if (price <= 0L) {
            long balance = EconomyMod.getEconomy(player.getServer()).getBalance(player.getUuid(), player.getName().getString());
            return TransactionResult.success("services.view_paid", balance);
        }
        return EconomyMod.getEconomy(player.getServer()).withdraw(
                player.getUuid(),
                player.getName().getString(),
                price,
                TransactionType.SERVICE_PAYMENT
        );
    }
}
