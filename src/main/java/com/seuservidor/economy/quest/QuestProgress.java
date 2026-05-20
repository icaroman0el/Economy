package com.seuservidor.economy.quest;

public record QuestProgress(int progress, int goal, boolean claimed) {
    public boolean complete() {
        return progress >= goal;
    }
}
