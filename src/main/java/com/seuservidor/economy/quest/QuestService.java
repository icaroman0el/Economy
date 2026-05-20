package com.seuservidor.economy.quest;

import com.seuservidor.economy.api.EconomyService;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.QuestConfig;
import com.seuservidor.economy.shop.ShopEntry;
import com.seuservidor.economy.util.ItemStackCodec;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class QuestService {
    private final EconomyService economyService;
    private final QuestConfig config;
    private final QuestProgressStore store;

    public QuestService(EconomyService economyService, QuestConfig config, QuestProgressStore store) {
        this.economyService = economyService;
        this.config = config;
        this.store = store;
    }

    public boolean enabled() {
        return config.enabled;
    }

    public List<QuestDefinition> quests() {
        return config.quests;
    }

    public Optional<QuestDefinition> find(String id) {
        return config.quests.stream().filter(quest -> quest.id().equals(id)).findFirst();
    }

    public QuestProgress progress(UUID uuid, QuestDefinition quest) {
        return store.get(uuid, quest, periodKey(quest));
    }

    public void onShopSell(ServerPlayerEntity player, ShopEntry entry, int quantity) {
        addProgress(player, "SHOP_SELL", entry.id(), quantity);
    }

    public void addProgress(ServerPlayerEntity player, String objectiveType, String target, int amount) {
        if (!enabled()) {
            return;
        }
        for (QuestDefinition quest : config.quests) {
            if (!objectiveType.equalsIgnoreCase(quest.objectiveType())) {
                continue;
            }
            if (!matchesTarget(quest.target(), target)) {
                continue;
            }

            QuestProgress before = progress(player.getUuid(), quest);
            QuestProgress after = store.addProgress(player.getUuid(), quest, periodKey(quest), amount);
            if (!before.complete() && after.complete()) {
                player.sendMessage(com.seuservidor.economy.util.Texts.message("quest.completed", java.util.Map.of(
                        "title", quest.title(),
                        "id", quest.id()
                )), false);
            }
        }
    }

    private boolean matchesTarget(String questTarget, String actualTarget) {
        if (questTarget == null || questTarget.isBlank() || "*".equals(questTarget)) {
            return true;
        }
        if (actualTarget == null || actualTarget.isBlank()) {
            return false;
        }
        return questTarget.equalsIgnoreCase(actualTarget);
    }

    public QuestResult claim(ServerPlayerEntity player, QuestDefinition quest) {
        String playerName = player.getName().getString();
        QuestProgress progress = progress(player.getUuid(), quest);
        if (progress.claimed()) {
            return QuestResult.failure("quest.already_claimed", economyService.getBalance(player.getUuid(), playerName));
        }
        if (!progress.complete()) {
            return QuestResult.failure("quest.incomplete", economyService.getBalance(player.getUuid(), playerName));
        }

        QuestReward reward = quest.reward();
        Item rewardItem = null;
        if (reward != null && reward.hasItemReward()) {
            rewardItem = ItemStackCodec.resolveItem(reward.itemId()).orElse(null);
            if (rewardItem == null) {
                return QuestResult.failure("shop.invalid_item", economyService.getBalance(player.getUuid(), playerName));
            }
            if (!ItemStackCodec.hasSpace(player.getInventory(), rewardItem, reward.itemCount())) {
                return QuestResult.failure("shop.inventory_full", economyService.getBalance(player.getUuid(), playerName));
            }
        }

        long resultingBalance = economyService.getBalance(player.getUuid(), playerName);
        if (reward != null && reward.coins() > 0) {
            TransactionResult deposit = economyService.deposit(player.getUuid(), playerName, reward.coins(), TransactionType.QUEST_REWARD);
            if (!deposit.success()) {
                return QuestResult.failure(deposit.messageKey(), deposit.resultingBalance());
            }
            resultingBalance = deposit.resultingBalance();
        }

        if (rewardItem != null) {
            ItemStack stack = new ItemStack(rewardItem, reward.itemCount());
            if (!player.getInventory().insertStack(stack)) {
                if (reward != null && reward.coins() > 0) {
                    economyService.withdraw(player.getUuid(), playerName, reward.coins(), TransactionType.QUEST_REWARD);
                }
                return QuestResult.failure("shop.inventory_full", economyService.getBalance(player.getUuid(), playerName));
            }
            player.getInventory().markDirty();
        }

        store.markClaimed(player.getUuid(), quest, periodKey(quest));
        return QuestResult.success("quest.claimed", resultingBalance);
    }

    private String periodKey(QuestDefinition quest) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        if ("weekly".equalsIgnoreCase(quest.period())) {
            WeekFields weekFields = WeekFields.ISO;
            return today.get(weekFields.weekBasedYear()) + "-W" + today.get(weekFields.weekOfWeekBasedYear());
        }
        return today.toString();
    }
}
