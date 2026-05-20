package com.seuservidor.economy.keys;

import com.seuservidor.economy.api.EconomyService;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.KeysConfig;
import com.seuservidor.economy.util.ItemStackCodec;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public final class CrateService {
    private final EconomyService economyService;
    private final KeyService keyService;
    private final KeysConfig config;

    public CrateService(EconomyService economyService, KeyService keyService, KeysConfig config) {
        this.economyService = economyService;
        this.keyService = keyService;
        this.config = config;
    }

    public boolean enabled() {
        return config.enabled;
    }

    public List<CrateDefinition> crates() {
        return config.crates;
    }

    public Optional<CrateDefinition> find(String id) {
        return config.crates.stream().filter(crate -> crate.id().equals(id)).findFirst();
    }

    public CrateOpenResult open(ServerPlayerEntity player, CrateDefinition crate) {
        String playerName = player.getName().getString();
        if (keyService.get(player.getUuid(), crate.keyId()) <= 0) {
            return CrateOpenResult.failure("crate.no_key", economyService.getBalance(player.getUuid(), playerName));
        }

        CrateReward reward = pickReward(crate);
        if (reward == null) {
            return CrateOpenResult.failure("crate.empty", economyService.getBalance(player.getUuid(), playerName));
        }

        Item rewardItem = null;
        if (reward.hasItemReward()) {
            rewardItem = ItemStackCodec.resolveItem(reward.itemId()).orElse(null);
            if (rewardItem == null) {
                return CrateOpenResult.failure("shop.invalid_item", economyService.getBalance(player.getUuid(), playerName));
            }
            if (!ItemStackCodec.hasSpace(player.getInventory(), rewardItem, reward.itemCount())) {
                return CrateOpenResult.failure("shop.inventory_full", economyService.getBalance(player.getUuid(), playerName));
            }
        }

        long resultingBalance = economyService.getBalance(player.getUuid(), playerName);
        if (reward.coins() > 0) {
            TransactionResult deposit = economyService.deposit(player.getUuid(), playerName, reward.coins(), TransactionType.CRATE_REWARD);
            if (!deposit.success()) {
                return CrateOpenResult.failure(deposit.messageKey(), deposit.resultingBalance());
            }
            resultingBalance = deposit.resultingBalance();
        }

        if (rewardItem != null) {
            ItemStack stack = new ItemStack(rewardItem, reward.itemCount());
            if (!player.getInventory().insertStack(stack)) {
                if (reward.coins() > 0) {
                    economyService.withdraw(player.getUuid(), playerName, reward.coins(), TransactionType.CRATE_REWARD);
                }
                return CrateOpenResult.failure("shop.inventory_full", economyService.getBalance(player.getUuid(), playerName));
            }
            player.getInventory().markDirty();
        }

        if (!keyService.take(player.getUuid(), crate.keyId(), 1)) {
            if (reward.coins() > 0) {
                economyService.withdraw(player.getUuid(), playerName, reward.coins(), TransactionType.CRATE_REWARD);
            }
            return CrateOpenResult.failure("crate.no_key", economyService.getBalance(player.getUuid(), playerName));
        }

        return CrateOpenResult.success(reward, resultingBalance);
    }

    private CrateReward pickReward(CrateDefinition crate) {
        List<CrateReward> rewards = crate.rewards().stream().filter(CrateReward::valid).toList();
        int totalWeight = rewards.stream().mapToInt(CrateReward::weight).sum();
        if (totalWeight <= 0) {
            return null;
        }
        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        for (CrateReward reward : rewards) {
            roll -= reward.weight();
            if (roll < 0) {
                return reward;
            }
        }
        return rewards.getLast();
    }
}
