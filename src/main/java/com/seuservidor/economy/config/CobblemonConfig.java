package com.seuservidor.economy.config;

public final class CobblemonConfig {
    public boolean enabled = true;
    public boolean notifyRewards = true;
    public boolean updateQuestProgress = true;
    public Rewards rewards = new Rewards();
    public EventRules events = new EventRules();

    public static CobblemonConfig defaults() {
        return new CobblemonConfig();
    }

    public void sanitize() {
        if (rewards == null) {
            rewards = new Rewards();
        }
        if (events == null) {
            events = new EventRules();
        }
        events.sanitize();
        rewards.captureCoins = Math.max(0L, rewards.captureCoins);
        rewards.shinyCaptureBonusCoins = Math.max(0L, rewards.shinyCaptureBonusCoins);
        rewards.wildBattleVictoryCoins = Math.max(0L, rewards.wildBattleVictoryCoins);
        rewards.evolutionCoins = Math.max(0L, rewards.evolutionCoins);
        rewards.pokedexProgressCoins = Math.max(0L, rewards.pokedexProgressCoins);
        rewards.berryHarvestCoins = Math.max(0L, rewards.berryHarvestCoins);
        rewards.apricornHarvestCoins = Math.max(0L, rewards.apricornHarvestCoins);
    }

    public static final class EventRules {
        public RewardRule capture = new RewardRule(true, 10L, true, "COBBLEMON_CAPTURE", "$species", 1, "cobblemon.reason.capture");
        public RewardRule shinyCapture = new RewardRule(true, 100L, true, "COBBLEMON_CAPTURE_SHINY", "$species", 1, "cobblemon.reason.shiny_capture");
        public RewardRule wildBattleVictory = new RewardRule(true, 3L, true, "COBBLEMON_WILD_BATTLE_WIN", "*", 1, "cobblemon.reason.wild_battle");
        public RewardRule evolution = new RewardRule(true, 50L, true, "COBBLEMON_EVOLVE", "$species", 1, "cobblemon.reason.evolution");
        public RewardRule pokedexProgress = new RewardRule(true, 25L, true, "COBBLEMON_POKEDEX_PROGRESS", "*", 1, "cobblemon.reason.pokedex");
        public RewardRule berryHarvest = new RewardRule(true, 1L, true, "COBBLEMON_BERRY_HARVEST", "$berry", 0, "cobblemon.reason.berry");
        public RewardRule apricornHarvest = new RewardRule(true, 1L, true, "COBBLEMON_APRICORN_HARVEST", "$apricorn", 1, "cobblemon.reason.apricorn");

        private void sanitize() {
            capture = sanitizeRule(capture, new RewardRule(true, 10L, true, "COBBLEMON_CAPTURE", "$species", 1, "cobblemon.reason.capture"));
            shinyCapture = sanitizeRule(shinyCapture, new RewardRule(true, 100L, true, "COBBLEMON_CAPTURE_SHINY", "$species", 1, "cobblemon.reason.shiny_capture"));
            wildBattleVictory = sanitizeRule(wildBattleVictory, new RewardRule(true, 3L, true, "COBBLEMON_WILD_BATTLE_WIN", "*", 1, "cobblemon.reason.wild_battle"));
            evolution = sanitizeRule(evolution, new RewardRule(true, 50L, true, "COBBLEMON_EVOLVE", "$species", 1, "cobblemon.reason.evolution"));
            pokedexProgress = sanitizeRule(pokedexProgress, new RewardRule(true, 25L, true, "COBBLEMON_POKEDEX_PROGRESS", "*", 1, "cobblemon.reason.pokedex"));
            berryHarvest = sanitizeRule(berryHarvest, new RewardRule(true, 1L, true, "COBBLEMON_BERRY_HARVEST", "$berry", 0, "cobblemon.reason.berry"));
            apricornHarvest = sanitizeRule(apricornHarvest, new RewardRule(true, 1L, true, "COBBLEMON_APRICORN_HARVEST", "$apricorn", 1, "cobblemon.reason.apricorn"));
        }

        private RewardRule sanitizeRule(RewardRule rule, RewardRule fallback) {
            RewardRule current = rule == null ? fallback : rule;
            current.coins = Math.max(0L, current.coins);
            if (current.questObjectiveType == null || current.questObjectiveType.isBlank()) {
                current.questObjectiveType = fallback.questObjectiveType;
            }
            if (current.questTarget == null || current.questTarget.isBlank()) {
                current.questTarget = fallback.questTarget;
            }
            current.questProgress = Math.max(0, current.questProgress);
            if (current.reasonMessageKey == null || current.reasonMessageKey.isBlank()) {
                current.reasonMessageKey = fallback.reasonMessageKey;
            }
            return current;
        }
    }

    public static final class RewardRule {
        public boolean enabled;
        public long coins;
        public boolean updateQuestProgress;
        public String questObjectiveType;
        public String questTarget;
        public int questProgress;
        public String reasonMessageKey;

        public RewardRule() {
        }

        private RewardRule(boolean enabled, long coins, boolean updateQuestProgress, String questObjectiveType, String questTarget, int questProgress, String reasonMessageKey) {
            this.enabled = enabled;
            this.coins = coins;
            this.updateQuestProgress = updateQuestProgress;
            this.questObjectiveType = questObjectiveType;
            this.questTarget = questTarget;
            this.questProgress = questProgress;
            this.reasonMessageKey = reasonMessageKey;
        }
    }

    public static final class Rewards {
        public long captureCoins = 10L;
        public long shinyCaptureBonusCoins = 100L;
        public long wildBattleVictoryCoins = 3L;
        public long evolutionCoins = 50L;
        public long pokedexProgressCoins = 25L;
        public long berryHarvestCoins = 1L;
        public long apricornHarvestCoins = 1L;
    }
}
