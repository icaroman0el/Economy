package com.seuservidor.economy.raid;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.CobbleRaidsConfig;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public final class CobbleRaidsIntegration {
    private static final String MOD_ID = "cobbleraids";
    private static boolean active;
    private static int ticksUntilPoll;
    private static Object spotManager;
    private static Method allSpotsMethod;

    private CobbleRaidsIntegration() {
    }

    public static void initialize() {
        if (!EconomyMod.cobbleRaidsConfig().enabled) {
            EconomyMod.LOGGER.info("Cobble Raids integration disabled by config");
            return;
        }
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) {
            EconomyMod.LOGGER.info("Cobble Raids not found; optional integration inactive");
            return;
        }

        try {
            Class<?> managerClass = Class.forName("com.cobbleraids.raid.RaidSpotManager");
            spotManager = managerClass.getField("INSTANCE").get(null);
            allSpotsMethod = managerClass.getMethod("allSpots");
            active = true;
            ServerTickEvents.END_SERVER_TICK.register(CobbleRaidsIntegration::tick);
            EconomyMod.LOGGER.info("Cobble Raids integration active");
        } catch (Throwable throwable) {
            active = false;
            EconomyMod.LOGGER.error("Failed to initialize Cobble Raids integration", throwable);
        }
    }

    public static boolean active() {
        return active;
    }

    private static void tick(MinecraftServer server) {
        CobbleRaidsConfig config = EconomyMod.cobbleRaidsConfig();
        if (!active || !config.enabled) {
            return;
        }
        ticksUntilPoll--;
        if (ticksUntilPoll > 0) {
            return;
        }
        ticksUntilPoll = config.pollIntervalTicks;

        try {
            Object result = allSpotsMethod.invoke(spotManager);
            if (!(result instanceof Collection<?> spots)) {
                return;
            }
            CobbleRaidsRewardState state = CobbleRaidsRewardState.get(server);
            for (Object spot : spots) {
                processSpot(server, state, spot, config);
            }
        } catch (Throwable throwable) {
            EconomyMod.LOGGER.warn("Failed to poll Cobble Raids spots", throwable);
        }
    }

    private static void processSpot(MinecraftServer server, CobbleRaidsRewardState state, Object spot, CobbleRaidsConfig config) throws ReflectiveOperationException {
        if (!booleanValue(spot, "getRewardsDelivered")) {
            return;
        }
        Map<UUID, Integer> participants = participants(spot);
        if (participants.isEmpty()) {
            return;
        }

        String awardKey = awardKey(spot);
        if (!state.markAwarded(awardKey)) {
            return;
        }

        String tier = stringValue(spot, "getActiveTier", "COMMON").toUpperCase();
        UUID finalHitter = uuidValue(spot, "getFinalHitter");
        int rewarded = 0;
        for (Map.Entry<UUID, Integer> entry : participants.entrySet()) {
            UUID uuid = entry.getKey();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
            if (player == null && !config.rewardOfflineParticipants) {
                continue;
            }
            int victories = Math.max(0, entry.getValue() == null ? 0 : entry.getValue());
            rewardParticipant(server, player, uuid, victories, finalHitter, tier, config);
            rewarded++;
        }
        if (rewarded > 0) {
            server.saveAll(false, false, true);
        }
    }

    private static void rewardParticipant(MinecraftServer server, ServerPlayerEntity player, UUID uuid, int victories, UUID finalHitter, String tier, CobbleRaidsConfig config) {
        long coins = coinsFor(victories, uuid.equals(finalHitter), tier, config);
        String name = player == null ? uuid.toString() : player.getName().getString();
        if (coins > 0L) {
            TransactionResult result = EconomyMod.getEconomy(server).deposit(uuid, name, coins, TransactionType.RAID_REWARD);
            if (result.success() && player != null && config.notifyRewards) {
                player.sendMessage(Texts.message("raids.reward", Map.of(
                        "amount", MoneyFormatter.format(coins),
                        "currency", EconomyMod.economyConfig().currencyName,
                        "tier", tier,
                        "victories", Integer.toString(victories)
                )), false);
            }
        }

        String keyId = config.keyId(tier);
        int keyAmount = config.keyAmount(tier);
        if (!keyId.isBlank() && keyAmount > 0) {
            EconomyMod.getKeys(server).add(uuid, keyId, keyAmount);
            if (player != null && config.notifyRewards) {
                player.sendMessage(Texts.message("raids.key_reward", Map.of(
                        "amount", Integer.toString(keyAmount),
                        "key", keyId,
                        "tier", tier
                )), false);
            }
        }

        if (player != null && config.updateQuestProgress && config.questProgressPerWin > 0) {
            EconomyMod.getQuests(server).addProgress(player, config.questObjectiveType, config.questTarget, config.questProgressPerWin);
        }
    }

    private static long coinsFor(int victories, boolean finalHit, String tier, CobbleRaidsConfig config) {
        double raw = config.baseCoins + (config.coinsPerVictory * (double) victories) + (finalHit ? config.finalHitBonusCoins : 0L);
        long scaled = Math.round(raw * config.multiplier(tier));
        if (config.maxCoinsPerPlayer > 0L) {
            scaled = Math.min(scaled, config.maxCoinsPerPlayer);
        }
        return Math.max(0L, scaled);
    }

    private static String awardKey(Object spot) throws ReflectiveOperationException {
        String id = stringValue(spot, "getId", "unknown");
        String pokemon = stringValue(spot, "getActivePokemonId", "");
        if (pokemon.isBlank()) {
            pokemon = stringValue(spot, "getConfiguredPokemon", "unknown");
        }
        String tier = stringValue(spot, "getActiveTier", "COMMON");
        String deadline = stringValue(spot, "getRaidDeadlineGameTime", "");
        if (deadline.isBlank()) {
            deadline = stringValue(spot, "getNextTransitionGameTime", "0");
        }
        return id + ":" + pokemon + ":" + tier + ":" + deadline;
    }

    @SuppressWarnings("unchecked")
    private static Map<UUID, Integer> participants(Object spot) throws ReflectiveOperationException {
        Object value = spot.getClass().getMethod("getParticipants").invoke(spot);
        if (value instanceof Map<?, ?> map) {
            return (Map<UUID, Integer>) map;
        }
        return Map.of();
    }

    private static boolean booleanValue(Object target, String methodName) throws ReflectiveOperationException {
        Object value = target.getClass().getMethod(methodName).invoke(target);
        return value instanceof Boolean bool && bool;
    }

    private static UUID uuidValue(Object target, String methodName) throws ReflectiveOperationException {
        Object value = target.getClass().getMethod(methodName).invoke(target);
        return value instanceof UUID uuid ? uuid : null;
    }

    private static String stringValue(Object target, String methodName, String fallback) throws ReflectiveOperationException {
        Object value = target.getClass().getMethod(methodName).invoke(target);
        return value == null ? fallback : value.toString();
    }
}
