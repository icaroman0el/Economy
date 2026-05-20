package com.seuservidor.economy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.seuservidor.economy.EconomyMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve(EconomyMod.MOD_ID);

    private ConfigManager() {
    }

    public static EconomyConfig loadEconomyConfig() {
        EconomyConfig config = load("economy.json", EconomyConfig.class, EconomyConfig.defaults());
        config.sanitize();
        save("economy.json", config);
        return config;
    }

    public static MessagesConfig loadMessagesConfig() {
        MessagesConfig config = load("messages.json", MessagesConfig.class, MessagesConfig.defaults());
        config.mergeDefaults();
        save("messages.json", config);
        return config;
    }

    public static ShopConfig loadShopConfig() {
        ShopConfig config = load("shops.json", ShopConfig.class, ShopConfig.defaults());
        config.sanitize();
        save("shops.json", config);
        return config;
    }

    public static QuestConfig loadQuestConfig() {
        QuestConfig config = load("quests.json", QuestConfig.class, QuestConfig.defaults());
        config.sanitize();
        save("quests.json", config);
        return config;
    }

    public static KeysConfig loadKeysConfig() {
        KeysConfig config = load("keys.json", KeysConfig.class, KeysConfig.defaults());
        config.sanitize();
        save("keys.json", config);
        return config;
    }

    public static MarketConfig loadMarketConfig() {
        MarketConfig config = load("market.json", MarketConfig.class, MarketConfig.defaults());
        config.sanitize();
        save("market.json", config);
        return config;
    }

    public static ServicesConfig loadServicesConfig() {
        ServicesConfig config = load("services.json", ServicesConfig.class, ServicesConfig.defaults());
        config.sanitize();
        save("services.json", config);
        return config;
    }

    public static PokemonDisplayConfig loadPokemonDisplayConfig() {
        PokemonDisplayConfig config = load("pokemon_display.json", PokemonDisplayConfig.class, PokemonDisplayConfig.defaults());
        config.sanitize();
        save("pokemon_display.json", config);
        return config;
    }

    public static TeleportConfig loadTeleportConfig() {
        TeleportConfig config = load("teleport.json", TeleportConfig.class, TeleportConfig.defaults());
        config.sanitize();
        save("teleport.json", config);
        return config;
    }

    public static PokemonMarketConfig loadPokemonMarketConfig() {
        PokemonMarketConfig config = load("pokemon_market.json", PokemonMarketConfig.class, PokemonMarketConfig.defaults());
        config.sanitize();
        save("pokemon_market.json", config);
        return config;
    }

    public static CobblemonConfig loadCobblemonConfig() {
        CobblemonConfig config = load("cobblemon.json", CobblemonConfig.class, CobblemonConfig.defaults());
        config.sanitize();
        save("cobblemon.json", config);
        return config;
    }

    public static CobbleRaidsConfig loadCobbleRaidsConfig() {
        CobbleRaidsConfig config = load("cobble_raids.json", CobbleRaidsConfig.class, CobbleRaidsConfig.defaults());
        config.sanitize();
        save("cobble_raids.json", config);
        return config;
    }

    public static CleanupVoteConfig loadCleanupVoteConfig() {
        CleanupVoteConfig config = load("cleanup_votes.json", CleanupVoteConfig.class, CleanupVoteConfig.defaults());
        config.sanitize();
        save("cleanup_votes.json", config);
        return config;
    }

    private static <T> T load(String fileName, Class<T> type, T defaults) {
        Path path = CONFIG_DIR.resolve(fileName);
        if (!Files.exists(path)) {
            save(fileName, defaults);
            return defaults;
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            T loaded = GSON.fromJson(reader, type);
            return loaded == null ? defaults : loaded;
        } catch (Exception exception) {
            EconomyMod.LOGGER.warn("Failed to load config {}, using defaults", fileName, exception);
            return defaults;
        }
    }

    private static void save(String fileName, Object config) {
        try {
            Files.createDirectories(CONFIG_DIR);
            try (Writer writer = Files.newBufferedWriter(CONFIG_DIR.resolve(fileName))) {
                GSON.toJson(config, writer);
            }
        } catch (IOException exception) {
            EconomyMod.LOGGER.error("Failed to save config {}", fileName, exception);
        }
    }
}
