package com.seuservidor.economy.config;

public final class EconomyConfig {
    public String currencyName = "Coins";
    public long startingBalance = 100L;
    public Long maxBalance = 1_000_000L;
    public boolean allowPay = true;
    public int adminPermissionLevel = 2;

    public static EconomyConfig defaults() {
        return new EconomyConfig();
    }

    public void sanitize() {
        if (currencyName == null || currencyName.isBlank()) {
            currencyName = "Coins";
        }
        if (startingBalance < 0) {
            startingBalance = 0;
        }
        if (maxBalance != null && maxBalance <= 0) {
            maxBalance = null;
        }
        if (maxBalance != null && startingBalance > maxBalance) {
            startingBalance = maxBalance;
        }
        if (adminPermissionLevel < 0) {
            adminPermissionLevel = 0;
        }
        if (adminPermissionLevel > 4) {
            adminPermissionLevel = 4;
        }
    }
}
