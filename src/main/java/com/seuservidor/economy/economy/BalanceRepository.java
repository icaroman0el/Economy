package com.seuservidor.economy.economy;

import com.seuservidor.economy.api.BalanceEntry;
import com.seuservidor.economy.config.EconomyConfig;
import net.minecraft.server.MinecraftServer;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class BalanceRepository {
    private final MinecraftServer server;
    private final EconomyConfig config;

    public BalanceRepository(MinecraftServer server, EconomyConfig config) {
        this.server = server;
        this.config = config;
    }

    public long getOrCreateBalance(UUID uuid, String name) {
        EconomyState state = state();
        if (!state.hasBalance(uuid)) {
            state.setBalance(uuid, config.startingBalance);
        }
        state.setKnownName(uuid, name);
        state.markDirty();
        return state.getBalance(uuid);
    }

    public long getExistingBalance(UUID uuid) {
        return state().getBalance(uuid);
    }

    public void setBalance(UUID uuid, String name, long balance) {
        EconomyState state = state();
        state.setBalance(uuid, balance);
        state.setKnownName(uuid, name);
        state.markDirty();
    }

    public List<BalanceEntry> getTopBalances(int limit) {
        return state().entries().stream()
                .sorted(Comparator.comparingLong(BalanceEntry::balance).reversed())
                .limit(limit)
                .toList();
    }

    private EconomyState state() {
        return EconomyState.get(server);
    }
}
