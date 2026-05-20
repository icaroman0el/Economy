package com.seuservidor.economy.keys;

import java.util.Map;
import java.util.UUID;

public final class KeyService {
    private final KeyState state;

    public KeyService(KeyState state) {
        this.state = state;
    }

    public Map<String, Integer> keys(UUID uuid) {
        return state.keys(uuid);
    }

    public int get(UUID uuid, String keyId) {
        return state.get(uuid, keyId);
    }

    public void add(UUID uuid, String keyId, int amount) {
        if (amount > 0) {
            state.add(uuid, keyId, amount);
        }
    }

    public boolean take(UUID uuid, String keyId, int amount) {
        return state.take(uuid, keyId, amount);
    }
}
