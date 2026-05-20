package com.seuservidor.economy.shop;

public record ShopEntry(String id, String itemId, long buyPrice, long sellPrice) {
    public boolean canBuy() {
        return buyPrice > 0;
    }

    public boolean canSell() {
        return sellPrice > 0;
    }
}
