package com.seuservidor.economy.cobblemon;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class ServerPokemonRewardService implements PokemonRewardService {
    @Override
    public void reward(ServerPlayerEntity player, long amount, String reasonMessageKey) {
        if (player == null || amount <= 0L) {
            return;
        }

        TransactionResult result = EconomyMod.getEconomy(player.getServer()).deposit(
                player.getUuid(),
                player.getName().getString(),
                amount,
                TransactionType.COBBLEMON_REWARD
        );
        if (!result.success()) {
            EconomyMod.LOGGER.warn("Could not pay Cobblemon reward {} to {}: {}", amount, player.getName().getString(), result.messageKey());
            return;
        }

        if (EconomyMod.cobblemonConfig().notifyRewards) {
            player.sendMessage(Texts.message("cobblemon.reward", Map.of(
                    "amount", MoneyFormatter.format(amount),
                    "reason", Texts.message(reasonMessageKey).getString()
            )), false);
        }
    }
}
