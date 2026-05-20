package com.seuservidor.economy.cobblemon;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.gui.ServicesGui;
import com.seuservidor.economy.util.Texts;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CobblemonIntegration {
    private static boolean active;

    private CobblemonIntegration() {
    }

    public static void initialize() {
        if (!EconomyMod.cobblemonConfig().enabled) {
            EconomyMod.LOGGER.info("Cobblemon integration disabled by config");
            return;
        }
        if (!FabricLoader.getInstance().isModLoaded("cobblemon")) {
            EconomyMod.LOGGER.info("Cobblemon not found; optional integration inactive");
            return;
        }

        try {
            new FabricCobblemonEventBridge(new ServerPokemonRewardService()).register();
            active = true;
            EconomyMod.LOGGER.info("Cobblemon integration active");
        } catch (Throwable throwable) {
            active = false;
            EconomyMod.LOGGER.error("Failed to initialize Cobblemon integration", throwable);
        }
    }

    public static boolean active() {
        return active;
    }

    public static int openServices(ServerPlayerEntity player) {
        if (!active) {
            player.sendMessage(Texts.message("services.cobblemon_required"), false);
            return 0;
        }
        ServicesGui.open(player);
        return 1;
    }

    public static int healParty(ServerPlayerEntity player) {
        if (!active) {
            player.sendMessage(Texts.message("services.cobblemon_required"), false);
            return 0;
        }
        return PokemonServiceActions.healParty(player);
    }

    public static int openIvs(ServerPlayerEntity player) {
        if (!active) {
            player.sendMessage(Texts.message("services.cobblemon_required"), false);
            return 0;
        }
        ServicesGui.openPokemonSelect(player, ServicesGui.Mode.IVS);
        return 1;
    }

    public static int openEvs(ServerPlayerEntity player) {
        if (!active) {
            player.sendMessage(Texts.message("services.cobblemon_required"), false);
            return 0;
        }
        ServicesGui.openPokemonSelect(player, ServicesGui.Mode.EVS);
        return 1;
    }

    public static int showPokemon(ServerPlayerEntity player, int partySlot) {
        if (!active) {
            player.sendMessage(Texts.message("pokeshow.cobblemon_required"), false);
            return 0;
        }
        return PokemonShowService.show(player, partySlot);
    }

    public static int pokemonMarketList(ServerPlayerEntity player) {
        if (!active) {
            player.sendMessage(Texts.message("pmarket.cobblemon_required"), false);
            return 0;
        }
        return PokemonMarketActions.list(player);
    }

    public static int pokemonMarketSell(ServerPlayerEntity player, int partySlot, long price) {
        if (!active) {
            player.sendMessage(Texts.message("pmarket.cobblemon_required"), false);
            return 0;
        }
        return PokemonMarketActions.sell(player, partySlot, price);
    }

    public static int pokemonMarketBuy(ServerPlayerEntity player, long id) {
        if (!active) {
            player.sendMessage(Texts.message("pmarket.cobblemon_required"), false);
            return 0;
        }
        return PokemonMarketActions.buy(player, id);
    }

    public static int pokemonMarketCancel(ServerPlayerEntity player, long id) {
        if (!active) {
            player.sendMessage(Texts.message("pmarket.cobblemon_required"), false);
            return 0;
        }
        return PokemonMarketActions.cancel(player, id);
    }

    public static int pokemonMarketPreview(ServerPlayerEntity player, long id) {
        if (!active) {
            player.sendMessage(Texts.message("pmarket.cobblemon_required"), false);
            return 0;
        }
        return PokemonMarketActions.preview(player, id);
    }
}
