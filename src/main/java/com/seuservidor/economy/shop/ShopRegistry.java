package com.seuservidor.economy.shop;

import com.seuservidor.economy.config.ShopConfig;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class ShopRegistry {
    private final ShopConfig config;
    private final Map<String, ShopEntry> entries = new LinkedHashMap<>();

    public ShopRegistry(ShopConfig config) {
        this.config = config;
        for (ShopEntry entry : config.entries) {
            entries.put(entry.id(), entry);
        }
    }

    public boolean enabled() {
        return config.enabled;
    }

    public int maxTransactionQuantity() {
        return config.maxTransactionQuantity;
    }

    public Optional<ShopEntry> get(String id) {
        return Optional.ofNullable(entries.get(id));
    }

    public Collection<ShopEntry> entries() {
        return entries.values();
    }

    public Set<String> ids() {
        return entries.keySet();
    }
}
