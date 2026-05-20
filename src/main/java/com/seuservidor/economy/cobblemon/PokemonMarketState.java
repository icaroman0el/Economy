package com.seuservidor.economy.cobblemon;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class PokemonMarketState extends PersistentState {
    private static final String STATE_ID = EconomyMod.MOD_ID + "_pokemon_market";
    private static final Type<PokemonMarketState> TYPE = new Type<>(PokemonMarketState::new, PokemonMarketState::fromNbt, null);

    private final List<PokemonMarketListing> listings = new ArrayList<>();
    private long nextListingId = 1L;

    public static PokemonMarketState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
    }

    private static PokemonMarketState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        PokemonMarketState state = new PokemonMarketState();
        state.nextListingId = Math.max(1L, nbt.getLong("nextListingId"));
        NbtList listingData = nbt.getList("listings", NbtElement.COMPOUND_TYPE);
        for (int index = 0; index < listingData.size(); index++) {
            NbtCompound value = listingData.getCompound(index);
            try {
                state.listings.add(new PokemonMarketListing(
                        value.getLong("id"),
                        UUID.fromString(value.getString("sellerUuid")),
                        value.getString("sellerName"),
                        value.getCompound("pokemon"),
                        value.getString("speciesName"),
                        value.getInt("level"),
                        value.getBoolean("shiny"),
                        value.getLong("price"),
                        value.getLong("createdAt")
                ));
            } catch (Exception exception) {
                EconomyMod.LOGGER.warn("Ignoring invalid Pokemon market listing {}", index, exception);
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putLong("nextListingId", nextListingId);
        NbtList listingData = new NbtList();
        for (PokemonMarketListing listing : listings) {
            NbtCompound value = new NbtCompound();
            value.putLong("id", listing.id());
            value.putString("sellerUuid", listing.sellerUuid().toString());
            value.putString("sellerName", listing.sellerName());
            value.put("pokemon", listing.pokemonNbt().copy());
            value.putString("speciesName", listing.speciesName());
            value.putInt("level", listing.level());
            value.putBoolean("shiny", listing.shiny());
            value.putLong("price", listing.price());
            value.putLong("createdAt", listing.createdAt());
            listingData.add(value);
        }
        nbt.put("listings", listingData);
        return nbt;
    }

    public List<PokemonMarketListing> listings() {
        return listings.stream()
                .sorted(Comparator.comparingLong(PokemonMarketListing::createdAt))
                .toList();
    }

    public long countBySeller(UUID sellerUuid) {
        return listings.stream().filter(listing -> listing.sellerUuid().equals(sellerUuid)).count();
    }

    public PokemonMarketListing add(UUID sellerUuid, String sellerName, NbtCompound pokemonNbt, String speciesName, int level, boolean shiny, long price) {
        PokemonMarketListing listing = new PokemonMarketListing(nextListingId++, sellerUuid, sellerName, pokemonNbt.copy(), speciesName, level, shiny, price, System.currentTimeMillis());
        listings.add(listing);
        markDirty();
        return listing;
    }

    public Optional<PokemonMarketListing> find(long id) {
        return listings.stream().filter(listing -> listing.id() == id).findFirst();
    }

    public boolean remove(long id) {
        boolean removed = listings.removeIf(listing -> listing.id() == id);
        if (removed) {
            markDirty();
        }
        return removed;
    }
}
