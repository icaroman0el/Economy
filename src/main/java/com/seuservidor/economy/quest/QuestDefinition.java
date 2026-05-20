package com.seuservidor.economy.quest;

public record QuestDefinition(
        String id,
        String title,
        String period,
        String objectiveType,
        String target,
        int goal,
        QuestReward reward
) {
}
