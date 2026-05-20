package com.seuservidor.economy;

import com.seuservidor.economy.command.BalanceCommand;
import com.seuservidor.economy.command.BaltopCommand;
import com.seuservidor.economy.command.CleanupVoteCommand;
import com.seuservidor.economy.command.EcoAdminCommand;
import com.seuservidor.economy.command.PayCommand;
import com.seuservidor.economy.command.PokemonShowCommand;
import com.seuservidor.economy.command.PokemonMarketCommand;
import com.seuservidor.economy.command.QuestCommand;
import com.seuservidor.economy.command.RandomTeleportCommand;
import com.seuservidor.economy.command.ShopCommand;
import com.seuservidor.economy.command.CrateCommand;
import com.seuservidor.economy.command.KeyCommand;
import com.seuservidor.economy.command.HelpCommand;
import com.seuservidor.economy.command.MarketCommand;
import com.seuservidor.economy.command.ServicesCommand;
import com.seuservidor.economy.command.TeleportRequestCommand;
import com.seuservidor.economy.cobblemon.CobblemonIntegration;
import com.seuservidor.economy.config.CobblemonConfig;
import com.seuservidor.economy.config.CobbleRaidsConfig;
import com.seuservidor.economy.config.CleanupVoteConfig;
import com.seuservidor.economy.config.ConfigManager;
import com.seuservidor.economy.config.EconomyConfig;
import com.seuservidor.economy.config.KeysConfig;
import com.seuservidor.economy.config.MarketConfig;
import com.seuservidor.economy.config.MessagesConfig;
import com.seuservidor.economy.config.PokemonDisplayConfig;
import com.seuservidor.economy.config.PokemonMarketConfig;
import com.seuservidor.economy.config.QuestConfig;
import com.seuservidor.economy.config.ServicesConfig;
import com.seuservidor.economy.config.ShopConfig;
import com.seuservidor.economy.config.TeleportConfig;
import com.seuservidor.economy.economy.BalanceRepository;
import com.seuservidor.economy.economy.ServerEconomyService;
import com.seuservidor.economy.economy.TransactionLogger;
import com.seuservidor.economy.keys.CrateService;
import com.seuservidor.economy.keys.KeyService;
import com.seuservidor.economy.keys.KeyState;
import com.seuservidor.economy.market.MarketService;
import com.seuservidor.economy.market.MarketState;
import com.seuservidor.economy.quest.QuestProgressStore;
import com.seuservidor.economy.quest.QuestService;
import com.seuservidor.economy.raid.CobbleRaidsIntegration;
import com.seuservidor.economy.shop.ShopRegistry;
import com.seuservidor.economy.shop.ShopService;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.WeakHashMap;

public final class EconomyMod implements ModInitializer {
    public static final String MOD_ID = "pokeeconomy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static EconomyConfig economyConfig;
    private static MessagesConfig messagesConfig;
    private static ShopConfig shopConfig;
    private static QuestConfig questConfig;
    private static KeysConfig keysConfig;
    private static MarketConfig marketConfig;
    private static ServicesConfig servicesConfig;
    private static PokemonDisplayConfig pokemonDisplayConfig;
    private static PokemonMarketConfig pokemonMarketConfig;
    private static TeleportConfig teleportConfig;
    private static CobblemonConfig cobblemonConfig;
    private static CobbleRaidsConfig cobbleRaidsConfig;
    private static CleanupVoteConfig cleanupVoteConfig;
    private static ShopRegistry shopRegistry;
    private static MinecraftServer currentServer;
    private static final Map<MinecraftServer, ServerEconomyService> SERVICES = new WeakHashMap<>();
    private static final Map<MinecraftServer, ShopService> SHOP_SERVICES = new WeakHashMap<>();
    private static final Map<MinecraftServer, QuestService> QUEST_SERVICES = new WeakHashMap<>();
    private static final Map<MinecraftServer, KeyService> KEY_SERVICES = new WeakHashMap<>();
    private static final Map<MinecraftServer, CrateService> CRATE_SERVICES = new WeakHashMap<>();
    private static final Map<MinecraftServer, MarketService> MARKET_SERVICES = new WeakHashMap<>();

    @Override
    public void onInitialize() {
        economyConfig = ConfigManager.loadEconomyConfig();
        messagesConfig = ConfigManager.loadMessagesConfig();
        shopConfig = ConfigManager.loadShopConfig();
        questConfig = ConfigManager.loadQuestConfig();
        keysConfig = ConfigManager.loadKeysConfig();
        marketConfig = ConfigManager.loadMarketConfig();
        servicesConfig = ConfigManager.loadServicesConfig();
        pokemonDisplayConfig = ConfigManager.loadPokemonDisplayConfig();
        pokemonMarketConfig = ConfigManager.loadPokemonMarketConfig();
        teleportConfig = ConfigManager.loadTeleportConfig();
        cobblemonConfig = ConfigManager.loadCobblemonConfig();
        cobbleRaidsConfig = ConfigManager.loadCobbleRaidsConfig();
        cleanupVoteConfig = ConfigManager.loadCleanupVoteConfig();
        shopRegistry = new ShopRegistry(shopConfig);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            BalanceCommand.register(dispatcher);
            PayCommand.register(dispatcher);
            BaltopCommand.register(dispatcher);
            EcoAdminCommand.register(dispatcher);
            ShopCommand.register(dispatcher);
            QuestCommand.register(dispatcher);
            KeyCommand.register(dispatcher);
            CrateCommand.register(dispatcher);
            MarketCommand.register(dispatcher);
            ServicesCommand.register(dispatcher);
            PokemonShowCommand.register(dispatcher);
            PokemonMarketCommand.register(dispatcher);
            TeleportRequestCommand.register(dispatcher);
            RandomTeleportCommand.register(dispatcher);
            CleanupVoteCommand.register(dispatcher);
            HelpCommand.register(dispatcher);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            getEconomy(server).getBalance(handler.player.getUuid(), handler.player.getName().getString());
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (currentServer == server) {
                currentServer = null;
            }
        });

        CobblemonIntegration.initialize();
        CobbleRaidsIntegration.initialize();

        LOGGER.info("PokeEconomy initialized");
    }

    public static void reloadConfigs(MinecraftServer server) {
        economyConfig = ConfigManager.loadEconomyConfig();
        messagesConfig = ConfigManager.loadMessagesConfig();
        shopConfig = ConfigManager.loadShopConfig();
        questConfig = ConfigManager.loadQuestConfig();
        keysConfig = ConfigManager.loadKeysConfig();
        marketConfig = ConfigManager.loadMarketConfig();
        servicesConfig = ConfigManager.loadServicesConfig();
        pokemonDisplayConfig = ConfigManager.loadPokemonDisplayConfig();
        pokemonMarketConfig = ConfigManager.loadPokemonMarketConfig();
        teleportConfig = ConfigManager.loadTeleportConfig();
        cobblemonConfig = ConfigManager.loadCobblemonConfig();
        cobbleRaidsConfig = ConfigManager.loadCobbleRaidsConfig();
        cleanupVoteConfig = ConfigManager.loadCleanupVoteConfig();
        shopRegistry = new ShopRegistry(shopConfig);

        synchronized (SERVICES) {
            SERVICES.remove(server);
        }
        synchronized (SHOP_SERVICES) {
            SHOP_SERVICES.remove(server);
        }
        synchronized (QUEST_SERVICES) {
            QUEST_SERVICES.remove(server);
        }
        synchronized (KEY_SERVICES) {
            KEY_SERVICES.remove(server);
        }
        synchronized (CRATE_SERVICES) {
            CRATE_SERVICES.remove(server);
        }
        synchronized (MARKET_SERVICES) {
            MARKET_SERVICES.remove(server);
        }

        LOGGER.info("PokeEconomy configs reloaded");
    }

    public static EconomyConfig economyConfig() {
        return economyConfig;
    }

    public static MessagesConfig messagesConfig() {
        return messagesConfig;
    }

    public static ShopRegistry shopRegistry() {
        return shopRegistry;
    }

    public static QuestConfig questConfig() {
        return questConfig;
    }

    public static KeysConfig keysConfig() {
        return keysConfig;
    }

    public static MarketConfig marketConfig() {
        return marketConfig;
    }

    public static ServicesConfig servicesConfig() {
        return servicesConfig;
    }

    public static PokemonDisplayConfig pokemonDisplayConfig() {
        return pokemonDisplayConfig;
    }

    public static PokemonMarketConfig pokemonMarketConfig() {
        return pokemonMarketConfig;
    }

    public static TeleportConfig teleportConfig() {
        return teleportConfig;
    }

    public static CobblemonConfig cobblemonConfig() {
        return cobblemonConfig;
    }

    public static CobbleRaidsConfig cobbleRaidsConfig() {
        return cobbleRaidsConfig;
    }

    public static CleanupVoteConfig cleanupVoteConfig() {
        return cleanupVoteConfig;
    }

    public static MinecraftServer currentServer() {
        return currentServer;
    }

    public static ServerEconomyService getEconomy(MinecraftServer server) {
        synchronized (SERVICES) {
            return SERVICES.computeIfAbsent(server, currentServer -> new ServerEconomyService(
                    new BalanceRepository(currentServer, economyConfig),
                    economyConfig,
                    new TransactionLogger()
            ));
        }
    }

    public static ShopService getShop(MinecraftServer server) {
        synchronized (SHOP_SERVICES) {
            return SHOP_SERVICES.computeIfAbsent(server, currentServer -> new ShopService(
                    getEconomy(currentServer),
                    shopRegistry
            ));
        }
    }

    public static QuestService getQuests(MinecraftServer server) {
        synchronized (QUEST_SERVICES) {
            return QUEST_SERVICES.computeIfAbsent(server, currentServer -> new QuestService(
                    getEconomy(currentServer),
                    questConfig,
                    QuestProgressStore.get(currentServer)
            ));
        }
    }

    public static KeyService getKeys(MinecraftServer server) {
        synchronized (KEY_SERVICES) {
            return KEY_SERVICES.computeIfAbsent(server, currentServer -> new KeyService(KeyState.get(currentServer)));
        }
    }

    public static CrateService getCrates(MinecraftServer server) {
        synchronized (CRATE_SERVICES) {
            return CRATE_SERVICES.computeIfAbsent(server, currentServer -> new CrateService(
                    getEconomy(currentServer),
                    getKeys(currentServer),
                    keysConfig
            ));
        }
    }

    public static MarketService getMarket(MinecraftServer server) {
        synchronized (MARKET_SERVICES) {
            return MARKET_SERVICES.computeIfAbsent(server, currentServer -> new MarketService(
                    getEconomy(currentServer),
                    marketConfig,
                    MarketState.get(currentServer)
            ));
        }
    }
}
