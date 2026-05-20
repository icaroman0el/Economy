package com.seuservidor.economy.cobblemon;

import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

public record PokemonMarketListing(
        long id,
        UUID sellerUuid,
        String sellerName,
        NbtCompound pokemonNbt,
        String speciesName,
        int level,
        boolean shiny,
        long price,
        long createdAt
) {
}
