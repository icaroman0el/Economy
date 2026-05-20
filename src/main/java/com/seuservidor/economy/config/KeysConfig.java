package com.seuservidor.economy.config;

import com.seuservidor.economy.keys.CrateDefinition;
import com.seuservidor.economy.keys.CrateReward;

import java.util.ArrayList;
import java.util.List;

public final class KeysConfig {
    public boolean enabled = true;
    public String defaultKeyIconItemId = "minecraft:tripwire_hook";
    public String emptyKeyringIconItemId = "minecraft:barrier";
    public String defaultCrateIconItemId = "minecraft:chest";
    public List<CrateDefinition> crates = defaultCrates();

    public static KeysConfig defaults() {
        return new KeysConfig();
    }

    public void sanitize() {
        if (defaultKeyIconItemId == null || defaultKeyIconItemId.isBlank()) {
            defaultKeyIconItemId = "minecraft:tripwire_hook";
        }
        if (emptyKeyringIconItemId == null || emptyKeyringIconItemId.isBlank()) {
            emptyKeyringIconItemId = "minecraft:barrier";
        }
        if (defaultCrateIconItemId == null || defaultCrateIconItemId.isBlank()) {
            defaultCrateIconItemId = "minecraft:chest";
        }
        if (crates == null) {
            crates = new ArrayList<>();
        }
        crates.removeIf(crate -> crate == null
                || crate.id() == null
                || crate.id().isBlank()
                || crate.keyId() == null
                || crate.keyId().isBlank()
                || crate.rewards() == null
                || crate.rewards().isEmpty());
        crates = crates.stream()
                .map(crate -> new CrateDefinition(
                        crate.id(),
                        crate.title(),
                        crate.keyId(),
                        crate.iconItemId() == null || crate.iconItemId().isBlank() ? defaultCrateIconItemId : crate.iconItemId(),
                        crate.rewards()
                ))
                .toList();
    }

    private static List<CrateDefinition> defaultCrates() {
        List<CrateDefinition> defaults = new ArrayList<>();
        defaults.add(new CrateDefinition("basic", "Basic Crate", "basic", "minecraft:chest", List.of(
                new CrateReward("coins_small", "Coins x50", 60, 50L, null, 0),
                new CrateReward("bread", "Bread x8", 30, 0L, "minecraft:bread", 8),
                new CrateReward("iron", "Iron Ingot x2", 10, 0L, "minecraft:iron_ingot", 2)
        )));
        defaults.add(new CrateDefinition("rare", "Rare Crate", "rare", "minecraft:ender_chest", List.of(
                new CrateReward("coins_medium", "Coins x200", 50, 200L, null, 0),
                new CrateReward("diamond", "Diamond x1", 25, 0L, "minecraft:diamond", 1),
                new CrateReward("golden_apple", "Golden Apple x1", 25, 0L, "minecraft:golden_apple", 1)
        )));
        return defaults;
    }
}
