package com.seuservidor.economy.quest;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class QuestProgressStore extends PersistentState {
    private static final String STATE_ID = EconomyMod.MOD_ID + "_quests";
    private static final Type<QuestProgressStore> TYPE = new Type<>(
            QuestProgressStore::new,
            QuestProgressStore::fromNbt,
            null
    );

    private final Map<UUID, Map<String, QuestProgressData>> progressByPlayer = new HashMap<>();

    public static QuestProgressStore get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
    }

    private static QuestProgressStore fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        QuestProgressStore store = new QuestProgressStore();
        NbtCompound players = nbt.getCompound("players");
        for (String uuidKey : players.getKeys()) {
            try {
                UUID uuid = UUID.fromString(uuidKey);
                NbtCompound quests = players.getCompound(uuidKey);
                Map<String, QuestProgressData> playerProgress = new HashMap<>();
                for (String questId : quests.getKeys()) {
                    NbtCompound questData = quests.getCompound(questId);
                    playerProgress.put(questId, new QuestProgressData(
                            questData.getString("periodKey"),
                            questData.getInt("progress"),
                            questData.getBoolean("claimed")
                    ));
                }
                store.progressByPlayer.put(uuid, playerProgress);
            } catch (IllegalArgumentException ignored) {
                EconomyMod.LOGGER.warn("Ignoring invalid quest progress UUID {}", uuidKey);
            }
        }
        return store;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound players = new NbtCompound();
        progressByPlayer.forEach((uuid, quests) -> {
            NbtCompound questData = new NbtCompound();
            quests.forEach((questId, progress) -> {
                NbtCompound value = new NbtCompound();
                value.putString("periodKey", progress.periodKey);
                value.putInt("progress", Math.max(0, progress.progress));
                value.putBoolean("claimed", progress.claimed);
                questData.put(questId, value);
            });
            players.put(uuid.toString(), questData);
        });
        nbt.put("players", players);
        return nbt;
    }

    public QuestProgress get(UUID uuid, QuestDefinition quest, String periodKey) {
        QuestProgressData data = data(uuid, quest.id(), periodKey);
        return new QuestProgress(Math.min(data.progress, quest.goal()), quest.goal(), data.claimed);
    }

    public QuestProgress addProgress(UUID uuid, QuestDefinition quest, String periodKey, int amount) {
        QuestProgressData data = data(uuid, quest.id(), periodKey);
        if (!data.claimed) {
            data.progress = Math.min(quest.goal(), data.progress + Math.max(0, amount));
            markDirty();
        }
        return new QuestProgress(data.progress, quest.goal(), data.claimed);
    }

    public void markClaimed(UUID uuid, QuestDefinition quest, String periodKey) {
        QuestProgressData data = data(uuid, quest.id(), periodKey);
        data.claimed = true;
        markDirty();
    }

    private QuestProgressData data(UUID uuid, String questId, String periodKey) {
        Map<String, QuestProgressData> playerProgress = progressByPlayer.computeIfAbsent(uuid, ignored -> new HashMap<>());
        QuestProgressData data = playerProgress.get(questId);
        if (data == null || !data.periodKey.equals(periodKey)) {
            data = new QuestProgressData(periodKey, 0, false);
            playerProgress.put(questId, data);
            markDirty();
        }
        return data;
    }

    private static final class QuestProgressData {
        private final String periodKey;
        private int progress;
        private boolean claimed;

        private QuestProgressData(String periodKey, int progress, boolean claimed) {
            this.periodKey = periodKey;
            this.progress = progress;
            this.claimed = claimed;
        }
    }
}
