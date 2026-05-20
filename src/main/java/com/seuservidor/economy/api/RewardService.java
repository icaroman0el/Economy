package com.seuservidor.economy.api;

import java.util.UUID;

public interface RewardService {
    TransactionResult rewardCoins(UUID playerUuid, String playerName, long amount);
}
