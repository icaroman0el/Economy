package com.seuservidor.economy.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CobbleRaidsConfig {
    public boolean enabled = true;
    public int pollIntervalTicks = 100;
    public boolean notifyRewards = true;
    public boolean rewardOfflineParticipants = true;
    public boolean updateQuestProgress = true;
    public String questObjectiveType = "COBBLERAIDS_WIN";
    public String questTarget = "*";
    public int questProgressPerWin = 1;
    public long baseCoins = 50L;
    public long coinsPerVictory = 15L;
    public long finalHitBonusCoins = 75L;
    public long maxCoinsPerPlayer = 5000L;
    public Map<String, Double> tierMultipliers = defaultMultipliers();
    public Map<String, String> keyRewards = defaultKeyRewards();
    public Map<String, Integer> keyAmounts = defaultKeyAmounts();

    public static CobbleRaidsConfig defaults() {
        return new CobbleRaidsConfig();
    }

    public void sanitize() {
        pollIntervalTicks = Math.max(20, pollIntervalTicks);
        questObjectiveType = blankToDefault(questObjectiveType, "COBBLERAIDS_WIN");
        questTarget = blankToDefault(questTarget, "*");
        questProgressPerWin = Math.max(0, questProgressPerWin);
        baseCoins = Math.max(0L, baseCoins);
        coinsPerVictory = Math.max(0L, coinsPerVictory);
        finalHitBonusCoins = Math.max(0L, finalHitBonusCoins);
        maxCoinsPerPlayer = Math.max(0L, maxCoinsPerPlayer);
        if (tierMultipliers == null) {
            tierMultipliers = defaultMultipliers();
        }
        defaultMultipliers().forEach(tierMultipliers::putIfAbsent);
        if (keyRewards == null) {
            keyRewards = defaultKeyRewards();
        }
        if (keyAmounts == null) {
            keyAmounts = defaultKeyAmounts();
        }
        defaultKeyAmounts().forEach(keyAmounts::putIfAbsent);
    }

    public double multiplier(String tier) {
        if (tier == null || tier.isBlank() || tierMultipliers == null) {
            return 1.0D;
        }
        return Math.max(0.0D, tierMultipliers.getOrDefault(tier.toUpperCase(), 1.0D));
    }

    public String keyId(String tier) {
        if (tier == null || keyRewards == null) {
            return "";
        }
        return keyRewards.getOrDefault(tier.toUpperCase(), "");
    }

    public int keyAmount(String tier) {
        if (tier == null || keyAmounts == null) {
            return 0;
        }
        return Math.max(0, keyAmounts.getOrDefault(tier.toUpperCase(), 0));
    }

    private static Map<String, Double> defaultMultipliers() {
        Map<String, Double> values = new LinkedHashMap<>();
        values.put("COMMON", 1.0D);
        values.put("LEGENDARY", 2.5D);
        values.put("SKIN", 4.0D);
        return values;
    }

    private static Map<String, String> defaultKeyRewards() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("COMMON", "common");
        values.put("LEGENDARY", "rare");
        values.put("SKIN", "rare");
        return values;
    }

    private static Map<String, Integer> defaultKeyAmounts() {
        Map<String, Integer> values = new LinkedHashMap<>();
        values.put("COMMON", 0);
        values.put("LEGENDARY", 1);
        values.put("SKIN", 2);
        return values;
    }

    private static String blankToDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
