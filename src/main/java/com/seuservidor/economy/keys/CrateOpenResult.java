package com.seuservidor.economy.keys;

public record CrateOpenResult(boolean success, String messageKey, CrateReward reward, long resultingBalance) {
    public static CrateOpenResult success(CrateReward reward, long resultingBalance) {
        return new CrateOpenResult(true, "crate.opened", reward, resultingBalance);
    }

    public static CrateOpenResult failure(String messageKey, long resultingBalance) {
        return new CrateOpenResult(false, messageKey, null, resultingBalance);
    }
}
