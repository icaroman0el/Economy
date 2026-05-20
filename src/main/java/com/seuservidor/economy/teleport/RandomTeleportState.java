package com.seuservidor.economy.teleport;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RandomTeleportState extends PersistentState {
    private static final String STATE_ID = EconomyMod.MOD_ID + "_rtp";
    private static final Type<RandomTeleportState> TYPE = new Type<>(
            RandomTeleportState::new,
            RandomTeleportState::fromNbt,
            null
    );

    private final Map<UUID, Long> lastUseMillis = new HashMap<>();

    public static RandomTeleportState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
    }

    private static RandomTeleportState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        RandomTeleportState state = new RandomTeleportState();
        NbtCompound players = nbt.getCompound("players");
        for (String key : players.getKeys()) {
            try {
                state.lastUseMillis.put(UUID.fromString(key), players.getLong(key));
            } catch (IllegalArgumentException ignored) {
                EconomyMod.LOGGER.warn("Ignoring invalid RTP cooldown UUID {}", key);
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound players = new NbtCompound();
        lastUseMillis.forEach((uuid, millis) -> players.putLong(uuid.toString(), millis));
        nbt.put("players", players);
        return nbt;
    }

    public long lastUseMillis(UUID uuid) {
        return lastUseMillis.getOrDefault(uuid, 0L);
    }

    public void markUsed(UUID uuid, long millis) {
        lastUseMillis.put(uuid, millis);
        markDirty();
    }
}
