package com.seuservidor.economy.cobblemon;

import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent;
import com.cobblemon.mod.common.api.events.berry.BerryHarvestEvent;
import com.cobblemon.mod.common.api.events.farming.ApricornHarvestEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokedexDataChangedEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import com.cobblemon.mod.common.api.events.pokemon.evolution.EvolutionCompleteEvent;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.config.CobblemonConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Locale;
import java.util.UUID;

public final class FabricCobblemonEventBridge implements CobblemonEventBridge {
    private final PokemonRewardService rewards;

    public FabricCobblemonEventBridge(PokemonRewardService rewards) {
        this.rewards = rewards;
    }

    @Override
    public void register() {
        CobblemonEvents.POKEMON_CAPTURED.subscribe(this::onPokemonCaptured);
        CobblemonEvents.BATTLE_VICTORY.subscribe(this::onBattleVictory);
        CobblemonEvents.EVOLUTION_COMPLETE.subscribe(this::onEvolutionComplete);
        CobblemonEvents.POKEDEX_DATA_CHANGED_POST.subscribe(this::onPokedexProgress);
        CobblemonEvents.BERRY_HARVEST.subscribe(this::onBerryHarvest);
        CobblemonEvents.APRICORN_HARVESTED.subscribe(this::onApricornHarvest);
    }

    private void onPokemonCaptured(PokemonCapturedEvent event) {
        ServerPlayerEntity player = event.getPlayer();
        Pokemon pokemon = event.getPokemon();
        applyRule(player, EconomyMod.cobblemonConfig().events.capture, speciesTarget(pokemon), 1);

        if (pokemon.getShiny()) {
            applyRule(player, EconomyMod.cobblemonConfig().events.shinyCapture, speciesTarget(pokemon), 1);
        }
    }

    private void onBattleVictory(BattleVictoryEvent event) {
        if (!event.getBattle().isPvW() || event.getWasWildCapture()) {
            return;
        }

        for (BattleActor winner : event.getWinners()) {
            if (winner.getType() != ActorType.PLAYER) {
                continue;
            }
            for (UUID uuid : winner.getPlayerUUIDs()) {
                ServerPlayerEntity player = event.getBattle().getPlayers().stream()
                        .filter(candidate -> candidate.getUuid().equals(uuid))
                        .findFirst()
                        .orElse(null);
                applyRule(player, EconomyMod.cobblemonConfig().events.wildBattleVictory, "*", 1);
            }
        }
    }

    private void onEvolutionComplete(EvolutionCompleteEvent event) {
        ServerPlayerEntity player = event.getPokemon().getOwnerPlayer();
        applyRule(player, EconomyMod.cobblemonConfig().events.evolution, speciesTarget(event.getPokemon()), 1);
    }

    private void onPokedexProgress(PokedexDataChangedEvent.Post event) {
        MinecraftServer server = EconomyMod.currentServer();
        if (server == null) {
            return;
        }
        ServerPlayerEntity player = server.getPlayerManager().getPlayer(event.getPlayerUUID());
        applyRule(player, EconomyMod.cobblemonConfig().events.pokedexProgress, "*", 1);
    }

    private void onBerryHarvest(BerryHarvestEvent event) {
        ServerPlayerEntity player = event.getPlayer();
        String target = event.getBerry().getIdentifier().getPath();
        applyRule(player, EconomyMod.cobblemonConfig().events.berryHarvest, normalize(target), Math.max(1, event.getDrops().size()));
    }

    private void onApricornHarvest(ApricornHarvestEvent event) {
        ServerPlayerEntity player = event.getPlayer();
        String target = normalize(event.getApricorn().name());
        applyRule(player, EconomyMod.cobblemonConfig().events.apricornHarvest, target, 1);
    }

    private void applyRule(ServerPlayerEntity player, CobblemonConfig.RewardRule rule, String eventTarget, int eventAmount) {
        if (player == null || rule == null || !rule.enabled) {
            return;
        }

        rewards.reward(player, rule.coins, rule.reasonMessageKey);
        if (!EconomyMod.cobblemonConfig().updateQuestProgress || !rule.updateQuestProgress) {
            return;
        }

        int progress = rule.questProgress > 0 ? rule.questProgress : Math.max(1, eventAmount);
        EconomyMod.getQuests(player.getServer()).addProgress(player, rule.questObjectiveType, resolveQuestTarget(rule.questTarget, eventTarget), progress);
    }

    private String resolveQuestTarget(String configuredTarget, String eventTarget) {
        if (configuredTarget == null || configuredTarget.isBlank()) {
            return "*";
        }
        if ("$species".equalsIgnoreCase(configuredTarget)
                || "$berry".equalsIgnoreCase(configuredTarget)
                || "$apricorn".equalsIgnoreCase(configuredTarget)
                || "$event".equalsIgnoreCase(configuredTarget)) {
            return eventTarget == null || eventTarget.isBlank() ? "*" : eventTarget;
        }
        return normalize(configuredTarget);
    }

    private String speciesTarget(Pokemon pokemon) {
        if (pokemon == null || pokemon.getSpecies() == null) {
            return "*";
        }
        return normalize(pokemon.getSpecies().showdownId());
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "*";
        }
        return value.toLowerCase(Locale.ROOT);
    }
}
