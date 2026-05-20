package com.seuservidor.economy.cobblemon;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.PokemonMarketConfig;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Map;

public final class PokemonMarketActions {
    private PokemonMarketActions() {
    }

    public static int list(ServerPlayerEntity player) {
        if (!EconomyMod.pokemonMarketConfig().enabled) {
            player.sendMessage(Texts.message("pmarket.disabled"), false);
            return 0;
        }
        PokemonMarketState state = PokemonMarketState.get(player.getServer());
        List<PokemonMarketListing> listings = state.listings();
        if (listings.isEmpty()) {
            player.sendMessage(Texts.message("pmarket.empty"), false);
            return 0;
        }
        player.sendMessage(Texts.message("pmarket.header"), false);
        for (PokemonMarketListing listing : listings) {
            player.sendMessage(Texts.message("pmarket.entry", Map.of(
                    "id", Long.toString(listing.id()),
                    "pokemon", summary(listing),
                    "price", MoneyFormatter.format(listing.price()),
                    "seller", listing.sellerName()
            )), false);
        }
        return listings.size();
    }

    public static int sell(ServerPlayerEntity seller, int partySlot, long price) {
        PokemonMarketConfig config = EconomyMod.pokemonMarketConfig();
        if (!config.enabled) {
            seller.sendMessage(Texts.message("pmarket.disabled"), false);
            return 0;
        }
        if (price <= 0L || price > config.maxListingPrice) {
            seller.sendMessage(Texts.message("pmarket.bad_price"), false);
            return 0;
        }
        PokemonMarketState state = PokemonMarketState.get(seller.getServer());
        if (state.countBySeller(seller.getUuid()) >= config.maxListingsPerPlayer) {
            seller.sendMessage(Texts.message("pmarket.limit"), false);
            return 0;
        }

        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(seller);
        Pokemon pokemon = party == null ? null : party.get(partySlot);
        if (pokemon == null) {
            seller.sendMessage(Texts.message("pmarket.empty_slot"), false);
            return 0;
        }
        if (config.listingFee > 0L) {
            TransactionResult fee = EconomyMod.getEconomy(seller.getServer()).withdraw(
                    seller.getUuid(),
                    seller.getName().getString(),
                    config.listingFee,
                    TransactionType.POKEMON_MARKET_FEE
            );
            if (!fee.success()) {
                seller.sendMessage(Texts.message(fee.messageKey()), false);
                return 0;
            }
        }

        NbtCompound pokemonNbt = pokemon.saveToNBT(seller.getServer().getRegistryManager(), new NbtCompound());
        String speciesName = pokemon.getSpecies().getTranslatedName().getString();
        int level = pokemon.getLevel();
        boolean shiny = pokemon.getShiny();

        if (!party.remove(pokemon)) {
            seller.sendMessage(Texts.message("pmarket.delivery_failed"), false);
            return 0;
        }
        party.sendTo(seller);

        PokemonMarketListing listing = state.add(seller.getUuid(), seller.getName().getString(), pokemonNbt, speciesName, level, shiny, price);
        seller.getServer().saveAll(false, false, true);
        seller.sendMessage(Texts.message("pmarket.listed", Map.of(
                "id", Long.toString(listing.id()),
                "price", MoneyFormatter.format(price)
        )), false);
        return 1;
    }

    public static int cancel(ServerPlayerEntity seller, long id) {
        if (!EconomyMod.pokemonMarketConfig().enabled) {
            seller.sendMessage(Texts.message("pmarket.disabled"), false);
            return 0;
        }
        PokemonMarketState state = PokemonMarketState.get(seller.getServer());
        PokemonMarketListing listing = state.find(id).orElse(null);
        if (listing == null || !listing.sellerUuid().equals(seller.getUuid())) {
            seller.sendMessage(Texts.message("pmarket.unknown"), false);
            return 0;
        }
        Pokemon pokemon = deserialize(seller, listing);
        if (pokemon == null || !deliver(seller, pokemon)) {
            seller.sendMessage(Texts.message("pmarket.delivery_failed"), false);
            return 0;
        }
        state.remove(id);
        seller.getServer().saveAll(false, false, true);
        seller.sendMessage(Texts.message("pmarket.cancelled", Map.of("id", Long.toString(id))), false);
        return 1;
    }

    public static int buy(ServerPlayerEntity buyer, long id) {
        if (!EconomyMod.pokemonMarketConfig().enabled) {
            buyer.sendMessage(Texts.message("pmarket.disabled"), false);
            return 0;
        }
        PokemonMarketState state = PokemonMarketState.get(buyer.getServer());
        PokemonMarketListing listing = state.find(id).orElse(null);
        if (listing == null) {
            buyer.sendMessage(Texts.message("pmarket.unknown"), false);
            return 0;
        }
        if (listing.sellerUuid().equals(buyer.getUuid())) {
            buyer.sendMessage(Texts.message("pmarket.own_listing"), false);
            return 0;
        }

        Pokemon pokemon = deserialize(buyer, listing);
        if (pokemon == null) {
            buyer.sendMessage(Texts.message("pmarket.delivery_failed"), false);
            return 0;
        }

        TransactionResult withdraw = EconomyMod.getEconomy(buyer.getServer()).withdraw(
                buyer.getUuid(),
                buyer.getName().getString(),
                listing.price(),
                TransactionType.POKEMON_MARKET_BUY
        );
        if (!withdraw.success()) {
            buyer.sendMessage(Texts.message(withdraw.messageKey()), false);
            return 0;
        }
        TransactionResult deposit = EconomyMod.getEconomy(buyer.getServer()).deposit(
                listing.sellerUuid(),
                listing.sellerName(),
                listing.price(),
                TransactionType.POKEMON_MARKET_SELL
        );
        if (!deposit.success()) {
            EconomyMod.getEconomy(buyer.getServer()).deposit(buyer.getUuid(), buyer.getName().getString(), listing.price(), TransactionType.POKEMON_MARKET_SELL);
            buyer.sendMessage(Texts.message(deposit.messageKey()), false);
            return 0;
        }
        if (!deliver(buyer, pokemon)) {
            EconomyMod.getEconomy(buyer.getServer()).deposit(buyer.getUuid(), buyer.getName().getString(), listing.price(), TransactionType.POKEMON_MARKET_SELL);
            EconomyMod.getEconomy(buyer.getServer()).withdraw(listing.sellerUuid(), listing.sellerName(), listing.price(), TransactionType.POKEMON_MARKET_BUY);
            buyer.sendMessage(Texts.message("pmarket.delivery_failed"), false);
            return 0;
        }

        state.remove(id);
        buyer.getServer().saveAll(false, false, true);
        buyer.sendMessage(Texts.message("pmarket.bought", Map.of(
                "id", Long.toString(id),
                "price", MoneyFormatter.format(listing.price())
        )), false);
        ServerPlayerEntity seller = buyer.getServer().getPlayerManager().getPlayer(listing.sellerUuid());
        if (seller != null) {
            seller.sendMessage(Texts.message("pmarket.sold", Map.of(
                    "id", Long.toString(id),
                    "price", MoneyFormatter.format(listing.price())
            )), false);
        }
        return 1;
    }

    public static int preview(ServerPlayerEntity player, long id) {
        if (!EconomyMod.pokemonMarketConfig().enabled) {
            player.sendMessage(Texts.message("pmarket.disabled"), false);
            return 0;
        }
        PokemonMarketListing listing = PokemonMarketState.get(player.getServer()).find(id).orElse(null);
        if (listing == null) {
            player.sendMessage(Texts.message("pmarket.unknown"), false);
            return 0;
        }
        Pokemon pokemon = deserialize(player, listing);
        if (pokemon == null) {
            player.sendMessage(Texts.message("pmarket.delivery_failed"), false);
            return 0;
        }
        player.sendMessage(Text.literal("Pokemon Market #" + listing.id() + " - " + MoneyFormatter.format(listing.price()) + " " + EconomyMod.economyConfig().currencyName).formatted(Formatting.GOLD), false);
        for (Text line : PokemonPreviewFormatter.format(pokemon, EconomyMod.pokemonDisplayConfig())) {
            player.sendMessage(line, false);
        }
        return 1;
    }

    public static Pokemon deserialize(ServerPlayerEntity player, PokemonMarketListing listing) {
        try {
            return Pokemon.Companion.loadFromNBT(player.getServer().getRegistryManager(), listing.pokemonNbt().copy());
        } catch (Exception exception) {
            EconomyMod.LOGGER.warn("Failed to deserialize Pokemon market listing {}", listing.id(), exception);
            return null;
        }
    }

    private static boolean deliver(ServerPlayerEntity player, Pokemon pokemon) {
        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(player);
        if (party == null) {
            return false;
        }
        boolean added = party.add(pokemon);
        party.sendTo(player);
        return added;
    }

    private static String summary(PokemonMarketListing listing) {
        return (listing.shiny() ? "Shiny " : "") + listing.speciesName() + " Lv." + listing.level();
    }
}
