package com.seuservidor.economy.util;

public final class MoneyFormatter {
    private MoneyFormatter() {
    }

    public static String format(long amount) {
        return Long.toString(amount);
    }
}
