package com.seuservidor.economy.config;

public final class PokemonMarketConfig {
    public boolean enabled = true;
    public int maxListingsPerPlayer = 3;
    public long listingFee = 0L;
    public long maxListingPrice = 1_000_000L;

    public static PokemonMarketConfig defaults() {
        return new PokemonMarketConfig();
    }

    public void sanitize() {
        maxListingsPerPlayer = Math.max(1, maxListingsPerPlayer);
        listingFee = Math.max(0L, listingFee);
        maxListingPrice = Math.max(1L, maxListingPrice);
    }
}
