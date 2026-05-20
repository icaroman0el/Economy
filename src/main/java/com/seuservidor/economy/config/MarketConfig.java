package com.seuservidor.economy.config;

public final class MarketConfig {
    public boolean enabled = true;
    public int maxListingsPerPlayer = 10;
    public long listingFee = 0L;
    public long maxListingPrice = 1_000_000L;

    public static MarketConfig defaults() {
        return new MarketConfig();
    }

    public void sanitize() {
        if (maxListingsPerPlayer < 1) {
            maxListingsPerPlayer = 1;
        }
        if (maxListingsPerPlayer > 54) {
            maxListingsPerPlayer = 54;
        }
        if (listingFee < 0) {
            listingFee = 0;
        }
        if (maxListingPrice < 1) {
            maxListingPrice = 1;
        }
    }
}
