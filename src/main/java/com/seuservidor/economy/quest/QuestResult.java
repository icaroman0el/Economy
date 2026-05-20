package com.seuservidor.economy.quest;

public record QuestResult(boolean success, String messageKey, long resultingBalance) {
    public static QuestResult success(String messageKey, long resultingBalance) {
        return new QuestResult(true, messageKey, resultingBalance);
    }

    public static QuestResult failure(String messageKey, long resultingBalance) {
        return new QuestResult(false, messageKey, resultingBalance);
    }
}
