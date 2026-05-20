package com.seuservidor.economy.api;

import java.util.UUID;

public record BalanceEntry(UUID uuid, String name, long balance) {
}
