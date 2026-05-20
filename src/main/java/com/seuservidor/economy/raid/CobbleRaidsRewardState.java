package com.seuservidor.economy.raid;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;

public final class CobbleRaidsRewardState extends PersistentState {
    private static final String STATE_ID = EconomyMod.MOD_ID + "_cobble_raids";
    private static final Type<CobbleRaidsRewardState> TYPE = new Type<>(
            CobbleRaidsRewardState::new,
            CobbleRaidsRewardState::fromNbt,
            null
    );

    private final Set<String> awardedRaidKeys = new HashSet<>();

    public static CobbleRaidsRewardState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
    }

    private static CobbleRaidsRewardState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        CobbleRaidsRewardState state = new CobbleRaidsRewardState();
        NbtList keys = nbt.getList("awardedRaidKeys", 8);
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.getString(i);
            if (!key.isBlank()) {
                state.awardedRaidKeys.add(key);
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList keys = new NbtList();
        awardedRaidKeys.stream()
                .sorted()
                .limit(4096)
                .forEach(key -> keys.add(NbtString.of(key)));
        nbt.put("awardedRaidKeys", keys);
        return nbt;
    }

    public boolean markAwarded(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        boolean added = awardedRaidKeys.add(key);
        if (added) {
            markDirty();
        }
        return added;
    }
}
