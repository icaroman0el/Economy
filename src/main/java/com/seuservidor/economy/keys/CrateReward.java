package com.seuservidor.economy.keys;

public record CrateReward(String id, String title, int weight, long coins, String itemId, int itemCount) {
    public boolean hasItemReward() {
        return itemId != null && !itemId.isBlank() && itemCount > 0;
    }

    public boolean valid() {
        return weight > 0 && (coins > 0 || hasItemReward());
    }
}
