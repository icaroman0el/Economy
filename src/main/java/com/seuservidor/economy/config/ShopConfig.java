package com.seuservidor.economy.config;

import com.seuservidor.economy.shop.ShopEntry;

import java.util.ArrayList;
import java.util.List;

public final class ShopConfig {
    public boolean enabled = true;
    public int maxTransactionQuantity = 64;
    public List<ShopEntry> entries = defaultEntries();

    public static ShopConfig defaults() {
        return new ShopConfig();
    }

    public void sanitize() {
        if (maxTransactionQuantity < 1) {
            maxTransactionQuantity = 1;
        }
        if (maxTransactionQuantity > 2304) {
            maxTransactionQuantity = 2304;
        }
        if (entries == null) {
            entries = new ArrayList<>();
        }
        entries.removeIf(entry -> entry == null || entry.id() == null || entry.id().isBlank() || entry.itemId() == null || entry.itemId().isBlank());
    }

    private static List<ShopEntry> defaultEntries() {
        List<ShopEntry> defaults = new ArrayList<>();
        defaults.add(new ShopEntry("apple", "minecraft:apple", 8L, 3L));
        defaults.add(new ShopEntry("bread", "minecraft:bread", 12L, 5L));
        defaults.add(new ShopEntry("carrot", "minecraft:carrot", 6L, 2L));
        defaults.add(new ShopEntry("wheat", "minecraft:wheat", 4L, 1L));
        defaults.add(new ShopEntry("iron_ingot", "minecraft:iron_ingot", 80L, 35L));
        defaults.add(new ShopEntry("poke_ball", "cobblemon:poke_ball", 80L, 25L));
        defaults.add(new ShopEntry("great_ball", "cobblemon:great_ball", 180L, 60L));
        defaults.add(new ShopEntry("ultra_ball", "cobblemon:ultra_ball", 360L, 120L));
        defaults.add(new ShopEntry("potion", "cobblemon:potion", 60L, 18L));
        defaults.add(new ShopEntry("super_potion", "cobblemon:super_potion", 140L, 45L));
        defaults.add(new ShopEntry("oran_berry", "cobblemon:oran_berry", 20L, 6L));
        defaults.add(new ShopEntry("sitrus_berry", "cobblemon:sitrus_berry", 35L, 10L));
        defaults.add(new ShopEntry("red_apricorn", "cobblemon:red_apricorn", 12L, 3L));
        defaults.add(new ShopEntry("blue_apricorn", "cobblemon:blue_apricorn", 12L, 3L));
        defaults.add(new ShopEntry("fire_stone", "cobblemon:fire_stone", 600L, 180L));
        defaults.add(new ShopEntry("water_stone", "cobblemon:water_stone", 600L, 180L));
        defaults.add(new ShopEntry("leftovers", "cobblemon:leftovers", 1200L, 300L));
        return defaults;
    }
}
