package com.seuservidor.economy.api;

public record TransactionResult(boolean success, String messageKey, long resultingBalance) {
    public static TransactionResult success(String messageKey, long resultingBalance) {
        return new TransactionResult(true, messageKey, resultingBalance);
    }

    public static TransactionResult failure(String messageKey, long resultingBalance) {
        return new TransactionResult(false, messageKey, resultingBalance);
    }
}
