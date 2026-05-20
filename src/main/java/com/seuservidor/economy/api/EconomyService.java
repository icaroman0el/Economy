package com.seuservidor.economy.api;

import java.util.List;
import java.util.UUID;

public interface EconomyService {
    long getBalance(UUID playerUuid, String playerName);

    TransactionResult deposit(UUID playerUuid, String playerName, long amount, TransactionType type);

    TransactionResult withdraw(UUID playerUuid, String playerName, long amount, TransactionType type);

    TransactionResult transfer(UUID fromUuid, String fromName, UUID toUuid, String toName, long amount);

    TransactionResult setBalance(UUID playerUuid, String playerName, long amount);

    List<BalanceEntry> getTopBalances(int limit);
}
