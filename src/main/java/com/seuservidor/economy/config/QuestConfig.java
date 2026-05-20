package com.seuservidor.economy.config;

import com.seuservidor.economy.quest.QuestDefinition;
import com.seuservidor.economy.quest.QuestReward;

import java.util.ArrayList;
import java.util.List;

public final class QuestConfig {
    public boolean enabled = true;
    public List<QuestDefinition> quests = defaultQuests();

    public static QuestConfig defaults() {
        return new QuestConfig();
    }

    public void sanitize() {
        if (quests == null) {
            quests = new ArrayList<>();
        }
        quests.removeIf(quest -> quest == null
                || quest.id() == null
                || quest.id().isBlank()
                || quest.objectiveType() == null
                || quest.objectiveType().isBlank()
                || quest.goal() <= 0);
    }

    private static List<QuestDefinition> defaultQuests() {
        List<QuestDefinition> defaults = new ArrayList<>();
        defaults.add(new QuestDefinition(
                "daily_sell_apples",
                "Venda 5 macas",
                "daily",
                "SHOP_SELL",
                "apple",
                5,
                new QuestReward(25L, "minecraft:bread", 2)
        ));
        defaults.add(new QuestDefinition(
                "weekly_sell_wheat",
                "Venda 32 trigos",
                "weekly",
                "SHOP_SELL",
                "wheat",
                32,
                new QuestReward(150L, "minecraft:iron_ingot", 1)
        ));
        defaults.add(new QuestDefinition(
                "daily_capture_5",
                "Capture 5 Pokemon",
                "daily",
                "COBBLEMON_CAPTURE",
                "*",
                5,
                new QuestReward(75L, "cobblemon:poke_ball", 3)
        ));
        defaults.add(new QuestDefinition(
                "daily_win_wild_10",
                "Venca 10 Pokemon selvagens",
                "daily",
                "COBBLEMON_WILD_BATTLE_WIN",
                "*",
                10,
                new QuestReward(100L, "cobblemon:potion", 2)
        ));
        defaults.add(new QuestDefinition(
                "weekly_evolve_3",
                "Evolua 3 Pokemon",
                "weekly",
                "COBBLEMON_EVOLVE",
                "*",
                3,
                new QuestReward(300L, "cobblemon:great_ball", 5)
        ));
        defaults.add(new QuestDefinition(
                "daily_harvest_apricorns",
                "Colete 16 apricorns",
                "daily",
                "COBBLEMON_APRICORN_HARVEST",
                "*",
                16,
                new QuestReward(60L, "cobblemon:poke_ball", 2)
        ));
        return defaults;
    }
}
