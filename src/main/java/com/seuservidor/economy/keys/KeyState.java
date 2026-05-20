package com.seuservidor.economy.keys;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class KeyState extends PersistentState {
    private static final String STATE_ID = EconomyMod.MOD_ID + "_keys";
    private static final Type<KeyState> TYPE = new Type<>(KeyState::new, KeyState::fromNbt, null);

    private final Map<UUID, Map<String, Integer>> keysByPlayer = new HashMap<>();

    public static KeyState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
    }

    private static KeyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        KeyState state = new KeyState();
        NbtCompound players = nbt.getCompound("players");
        for (String uuidKey : players.getKeys()) {
            try {
                UUID uuid = UUID.fromString(uuidKey);
                NbtCompound keyData = players.getCompound(uuidKey);
                Map<String, Integer> keys = new HashMap<>();
                for (String keyId : keyData.getKeys()) {
                    int amount = keyData.getInt(keyId);
                    if (amount > 0) {
                        keys.put(keyId, amount);
                    }
                }
                state.keysByPlayer.put(uuid, keys);
            } catch (IllegalArgumentException ignored) {
                EconomyMod.LOGGER.warn("Ignoring invalid key UUID {}", uuidKey);
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound players = new NbtCompound();
        keysByPlayer.forEach((uuid, keys) -> {
            NbtCompound keyData = new NbtCompound();
            keys.forEach((keyId, amount) -> {
                if (amount > 0) {
                    keyData.putInt(keyId, amount);
                }
            });
            players.put(uuid.toString(), keyData);
        });
        nbt.put("players", players);
        return nbt;
    }

    public Map<String, Integer> keys(UUID uuid) {
        return new HashMap<>(keysByPlayer.getOrDefault(uuid, Map.of()));
    }

    public int get(UUID uuid, String keyId) {
        return keysByPlayer.getOrDefault(uuid, Map.of()).getOrDefault(keyId, 0);
    }

    public void add(UUID uuid, String keyId, int amount) {
        Map<String, Integer> keys = keysByPlayer.computeIfAbsent(uuid, ignored -> new HashMap<>());
        keys.put(keyId, Math.max(0, keys.getOrDefault(keyId, 0) + amount));
        markDirty();
    }

    public boolean take(UUID uuid, String keyId, int amount) {
        int current = get(uuid, keyId);
        if (amount <= 0 || current < amount) {
            return false;
        }
        Map<String, Integer> keys = keysByPlayer.computeIfAbsent(uuid, ignored -> new HashMap<>());
        int next = current - amount;
        if (next == 0) {
            keys.remove(keyId);
        } else {
            keys.put(keyId, next);
        }
        markDirty();
        return true;
    }
}
