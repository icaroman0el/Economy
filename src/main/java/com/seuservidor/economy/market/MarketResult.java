package com.seuservidor.economy.market;

public record MarketResult(boolean success, String messageKey, long listingId) {
    public static MarketResult success(String messageKey, long listingId) {
        return new MarketResult(true, messageKey, listingId);
    }

    public static MarketResult failure(String messageKey) {
        return new MarketResult(false, messageKey, -1L);
    }
}
