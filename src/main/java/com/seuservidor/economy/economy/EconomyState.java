package com.seuservidor.economy.economy;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.BalanceEntry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class EconomyState extends PersistentState {
    private static final String STATE_ID = EconomyMod.MOD_ID + "_balances";
    private static final Type<EconomyState> TYPE = new Type<>(
            EconomyState::new,
            EconomyState::fromNbt,
            null
    );

    private final Map<UUID, Long> balances = new HashMap<>();
    private final Map<UUID, String> knownNames = new HashMap<>();

    public static EconomyState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
    }

    private static EconomyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        EconomyState state = new EconomyState();
        NbtCompound balanceData = nbt.getCompound("balances");
        for (String key : balanceData.getKeys()) {
            try {
                state.balances.put(UUID.fromString(key), balanceData.getLong(key));
            } catch (IllegalArgumentException ignored) {
                EconomyMod.LOGGER.warn("Ignoring invalid economy UUID {}", key);
            }
        }

        NbtCompound nameData = nbt.getCompound("knownNames");
        for (String key : nameData.getKeys()) {
            try {
                state.knownNames.put(UUID.fromString(key), nameData.getString(key));
            } catch (IllegalArgumentException ignored) {
                EconomyMod.LOGGER.warn("Ignoring invalid economy name UUID {}", key);
            }
        }

        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound balanceData = new NbtCompound();
        balances.forEach((uuid, balance) -> balanceData.putLong(uuid.toString(), Math.max(0L, balance)));
        nbt.put("balances", balanceData);

        NbtCompound nameData = new NbtCompound();
        knownNames.forEach((uuid, name) -> nameData.putString(uuid.toString(), name));
        nbt.put("knownNames", nameData);

        return nbt;
    }

    public boolean hasBalance(UUID uuid) {
        return balances.containsKey(uuid);
    }

    public long getBalance(UUID uuid) {
        return balances.getOrDefault(uuid, 0L);
    }

    public void setBalance(UUID uuid, long balance) {
        balances.put(uuid, Math.max(0L, balance));
    }

    public void setKnownName(UUID uuid, String name) {
        if (name != null && !name.isBlank()) {
            knownNames.put(uuid, name);
        }
    }

    public List<BalanceEntry> entries() {
        List<BalanceEntry> entries = new ArrayList<>();
        balances.forEach((uuid, balance) -> entries.add(new BalanceEntry(
                uuid,
                knownNames.getOrDefault(uuid, uuid.toString()),
                Math.max(0L, balance)
        )));
        return entries;
    }
}
