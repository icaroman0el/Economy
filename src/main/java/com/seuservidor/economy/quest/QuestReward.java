package com.seuservidor.economy.quest;

public record QuestReward(long coins, String itemId, int itemCount) {
    public boolean hasItemReward() {
        return itemId != null && !itemId.isBlank() && itemCount > 0;
    }
}
