package com.seuservidor.economy.shop;

public record ShopPurchaseResult(boolean success, String messageKey, long price, long resultingBalance) {
    public static ShopPurchaseResult success(String messageKey, long price, long resultingBalance) {
        return new ShopPurchaseResult(true, messageKey, price, resultingBalance);
    }

    public static ShopPurchaseResult failure(String messageKey, long price, long resultingBalance) {
        return new ShopPurchaseResult(false, messageKey, price, resultingBalance);
    }
}
