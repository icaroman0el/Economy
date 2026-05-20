package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class HelpCommand {
    private HelpCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("help")
                .then(CommandManager.literal("economy")
                        .executes(context -> send(context.getSource(), null))
                        .then(CommandManager.argument("language", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    builder.suggest("pt_br");
                                    builder.suggest("en_us");
                                    return builder.buildFuture();
                                })
                                .executes(context -> send(
                                        context.getSource(),
                                        StringArgumentType.getString(context, "language")
                                )))));
        dispatcher.register(CommandManager.literal("ecohelp")
                .executes(context -> send(context.getSource(), null)));
    }

    private static int send(ServerCommandSource source, String language) {
        String resolved = resolveLanguage(source, language);
        for (String line : lines(resolved)) {
            source.sendFeedback(() -> Text.literal(line).formatted(Formatting.YELLOW), false);
        }
        return 1;
    }

    private static String resolveLanguage(ServerCommandSource source, String requested) {
        if (requested != null && requested.equalsIgnoreCase("en_us")) {
            return "en_us";
        }
        if (requested != null && requested.equalsIgnoreCase("pt_br")) {
            return "pt_br";
        }
        ServerPlayerEntity player = source.getPlayer();
        if (player != null && player.getClientOptions().language().equalsIgnoreCase("en_us")) {
            return "en_us";
        }
        return "pt_br";
    }

    private static List<String> lines(String language) {
        if ("en_us".equals(language)) {
            return List.of(
                    "PokeEconomy Help",
                    "/bal - show your balance",
                    "/pay <player> <amount> - pay another player",
                    "/shop - open the server shop",
                    "/market - open the player market",
                    "/pmarket - list Pokemon market listings",
                    "/pmarket sell <slot> <price> - list a party Pokemon",
                    "/tpa <player> - request teleport to a player",
                    "/rtp - random teleport (10h cooldown by default)",
                    "/vote clearitems or /vote clearpokemon - start cleanup vote",
                    "/market sell <price> - list the item in your main hand",
                    "/market cancel <id> - cancel your listing",
                    "/quest - open quests",
                    "/services - open paid Pokemon services",
                    "/pokeshow <1-6> - share a party Pokemon preview",
                    "/keys or /keyring - view your keys",
                    "/crate - open crates"
            );
        }
        return List.of(
                "Ajuda PokeEconomy",
                "/bal - mostra seu saldo",
                "/pay <player> <valor> - paga outro jogador",
                "/shop - abre a loja do servidor",
                "/market - abre o mercado entre jogadores",
                "/pmarket - lista anuncios de Pokemon",
                "/pmarket sell <slot> <preco> - anuncia um Pokemon do time",
                "/tpa <player> - pede teleporte ate um jogador",
                "/rtp - teleporte aleatorio (10h por padrao)",
                "/vote clearitems ou /vote clearpokemon - inicia votacao de limpeza",
                "/market sell <preco> - anuncia o item da mao principal",
                "/market cancel <id> - cancela seu anuncio",
                "/quest - abre as missoes",
                "/services - abre servicos pagos de Pokemon",
                "/pokeshow <1-6> - mostra um Pokemon do seu time",
                "/keys ou /keyring - mostra suas chaves",
                "/crate - abre as crates"
        );
    }
}
