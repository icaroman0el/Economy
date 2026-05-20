package com.seuservidor.economy.economy;

import com.seuservidor.economy.api.BalanceEntry;
import com.seuservidor.economy.api.EconomyService;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.EconomyConfig;

import java.util.List;
import java.util.UUID;

public final class ServerEconomyService implements EconomyService {
    private final BalanceRepository repository;
    private final EconomyConfig config;
    private final TransactionLogger transactionLogger;

    public ServerEconomyService(BalanceRepository repository, EconomyConfig config, TransactionLogger transactionLogger) {
        this.repository = repository;
        this.config = config;
        this.transactionLogger = transactionLogger;
    }

    @Override
    public long getBalance(UUID playerUuid, String playerName) {
        return repository.getOrCreateBalance(playerUuid, playerName);
    }

    @Override
    public TransactionResult deposit(UUID playerUuid, String playerName, long amount, TransactionType type) {
        if (amount <= 0) {
            return TransactionResult.failure("error.invalid_amount", repository.getOrCreateBalance(playerUuid, playerName));
        }

        long current = repository.getOrCreateBalance(playerUuid, playerName);
        if (Long.MAX_VALUE - current < amount) {
            return TransactionResult.failure("error.overflow", current);
        }

        long next = current + amount;
        if (config.maxBalance != null && next > config.maxBalance) {
            return TransactionResult.failure("error.max_balance", current);
        }

        repository.setBalance(playerUuid, playerName, next);
        transactionLogger.log(type, null, playerUuid, amount, next);
        return TransactionResult.success("success", next);
    }

    @Override
    public TransactionResult withdraw(UUID playerUuid, String playerName, long amount, TransactionType type) {
        if (amount <= 0) {
            return TransactionResult.failure("error.invalid_amount", repository.getOrCreateBalance(playerUuid, playerName));
        }

        long current = repository.getOrCreateBalance(playerUuid, playerName);
        if (current < amount) {
            return TransactionResult.failure("error.insufficient_funds", current);
        }

        long next = current - amount;
        repository.setBalance(playerUuid, playerName, next);
        transactionLogger.log(type, playerUuid, null, amount, next);
        return TransactionResult.success("success", next);
    }

    @Override
    public TransactionResult transfer(UUID fromUuid, String fromName, UUID toUuid, String toName, long amount) {
        if (!config.allowPay) {
            return TransactionResult.failure("pay.disabled", repository.getOrCreateBalance(fromUuid, fromName));
        }
        if (fromUuid.equals(toUuid)) {
            return TransactionResult.failure("pay.self", repository.getOrCreateBalance(fromUuid, fromName));
        }
        if (amount <= 0) {
            return TransactionResult.failure("error.invalid_amount", repository.getOrCreateBalance(fromUuid, fromName));
        }

        long fromBalance = repository.getOrCreateBalance(fromUuid, fromName);
        long toBalance = repository.getOrCreateBalance(toUuid, toName);
        if (fromBalance < amount) {
            return TransactionResult.failure("error.insufficient_funds", fromBalance);
        }
        if (Long.MAX_VALUE - toBalance < amount) {
            return TransactionResult.failure("error.overflow", fromBalance);
        }

        long nextToBalance = toBalance + amount;
        if (config.maxBalance != null && nextToBalance > config.maxBalance) {
            return TransactionResult.failure("error.max_balance", fromBalance);
        }

        long nextFromBalance = fromBalance - amount;
        repository.setBalance(fromUuid, fromName, nextFromBalance);
        repository.setBalance(toUuid, toName, nextToBalance);
        transactionLogger.log(TransactionType.PAY, fromUuid, toUuid, amount, nextFromBalance);
        return TransactionResult.success("success", nextFromBalance);
    }

    @Override
    public TransactionResult setBalance(UUID playerUuid, String playerName, long amount) {
        if (amount < 0) {
            return TransactionResult.failure("error.invalid_set_amount", repository.getOrCreateBalance(playerUuid, playerName));
        }
        if (config.maxBalance != null && amount > config.maxBalance) {
            return TransactionResult.failure("error.max_balance", repository.getOrCreateBalance(playerUuid, playerName));
        }

        repository.setBalance(playerUuid, playerName, amount);
        transactionLogger.log(TransactionType.ADMIN_SET, null, playerUuid, amount, amount);
        return TransactionResult.success("success", amount);
    }

    @Override
    public List<BalanceEntry> getTopBalances(int limit) {
        return repository.getTopBalances(limit);
    }
}
