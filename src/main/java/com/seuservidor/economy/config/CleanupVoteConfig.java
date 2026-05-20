package com.seuservidor.economy.config;

public final class CleanupVoteConfig {
    public boolean enabled = true;
    public int durationSeconds = 60;
    public double requiredYesRatio = 0.6D;
    public int minimumVotes = 1;
    public int cooldownSeconds = 600;
    public boolean allowClearItems = true;
    public boolean allowClearWildPokemon = true;
    public boolean broadcastResult = true;

    public static CleanupVoteConfig defaults() {
        return new CleanupVoteConfig();
    }

    public void sanitize() {
        durationSeconds = Math.max(10, durationSeconds);
        requiredYesRatio = Math.max(0.0D, Math.min(1.0D, requiredYesRatio));
        minimumVotes = Math.max(1, minimumVotes);
        cooldownSeconds = Math.max(0, cooldownSeconds);
    }
}
