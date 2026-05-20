package com.seuservidor.economy.cobblemon;

import net.minecraft.server.network.ServerPlayerEntity;

public interface PokemonRewardService {
    void reward(ServerPlayerEntity player, long amount, String reasonMessageKey);
}
