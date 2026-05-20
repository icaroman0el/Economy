package com.seuservidor.economy.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MessagesConfig {
    public Map<String, String> messages = defaultMessages();

    public static MessagesConfig defaults() {
        return new MessagesConfig();
    }

    public void mergeDefaults() {
        if (messages == null) {
            messages = new LinkedHashMap<>();
        }
        migrateLegacyTeleportMessages();
        defaultMessages().forEach(messages::putIfAbsent);
    }

    public String get(String key) {
        mergeDefaults();
        return messages.getOrDefault(key, key);
    }

    private static Map<String, String> defaultMessages() {
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("balance.self", "Seu saldo: {balance} {currency}");
        defaults.put("pay.sent", "Voce pagou {amount} {currency} para {player}.");
        defaults.put("pay.received", "Voce recebeu {amount} {currency} de {player}.");
        defaults.put("pay.disabled", "Pagamentos entre jogadores estao desativados.");
        defaults.put("pay.self", "Voce nao pode pagar para si mesmo.");
        defaults.put("baltop.empty", "Nenhum saldo registrado ainda.");
        defaults.put("baltop.header", "Top saldos:");
        defaults.put("baltop.entry", "#{position} {player}: {balance} {currency}");
        defaults.put("eco.give", "Adicionado {amount} {currency} ao saldo de {player}. Novo saldo: {balance} {currency}.");
        defaults.put("eco.take", "Removido {amount} {currency} do saldo de {player}. Novo saldo: {balance} {currency}.");
        defaults.put("eco.set", "Saldo de {player} definido para {balance} {currency}.");
        defaults.put("eco.reload", "Configs do PokeEconomy recarregadas.");
        defaults.put("shop.disabled", "A loja esta desativada.");
        defaults.put("shop.empty", "Nenhum item de loja valido foi configurado.");
        defaults.put("shop.header", "Itens da loja:");
        defaults.put("shop.entry", "{id}: {item} | comprar {buyPrice} {currency} | vender {sellPrice} {currency}");
        defaults.put("shop.unknown", "Item de loja desconhecido: {id}.");
        defaults.put("shop.invalid_item", "O item configurado para {id} nao existe no registry atual.");
        defaults.put("shop.buy_disabled", "Este item nao pode ser comprado.");
        defaults.put("shop.sell_disabled", "Este item nao pode ser vendido.");
        defaults.put("shop.inventory_full", "Nao ha espaco suficiente no inventario.");
        defaults.put("shop.not_enough_items", "Voce nao tem itens suficientes para vender.");
        defaults.put("shop.buy_success", "Voce comprou {quantity}x {item} por {price} {currency}. Saldo: {balance} {currency}.");
        defaults.put("shop.sell_success", "Voce vendeu {quantity}x {item} por {price} {currency}. Saldo: {balance} {currency}.");
        defaults.put("quest.disabled", "Missoes estao desativadas.");
        defaults.put("quest.empty", "Nenhuma missao configurada.");
        defaults.put("quest.header", "Missoes:");
        defaults.put("quest.entry", "{id}: {title} [{progress}/{goal}] recompensa: {coins} {currency}, {itemReward}");
        defaults.put("quest.completed", "Missao completa: {title}. Use /quest claim {id}.");
        defaults.put("quest.unknown", "Missao desconhecida: {id}.");
        defaults.put("quest.incomplete", "Essa missao ainda nao foi concluida.");
        defaults.put("quest.already_claimed", "Voce ja coletou essa recompensa neste periodo.");
        defaults.put("quest.claimed", "Recompensa coletada: {title}. Saldo: {balance} {currency}.");
        defaults.put("keys.header", "Suas chaves:");
        defaults.put("keys.entry", "{key}: {amount}");
        defaults.put("keys.empty", "Voce nao tem chaves.");
        defaults.put("key.give", "Adicionadas {amount} chave(s) {key} para {player}.");
        defaults.put("key.take", "Removidas {amount} chave(s) {key} de {player}.");
        defaults.put("crate.disabled", "Crates estao desativadas.");
        defaults.put("crate.header", "Crates:");
        defaults.put("crate.entry", "{id}: {title} | chave: {key} | recompensas: {rewards}");
        defaults.put("crate.unknown", "Crate desconhecida: {id}.");
        defaults.put("crate.no_key", "Voce nao tem a chave necessaria: {key}.");
        defaults.put("crate.empty", "Nenhuma crate configurada.");
        defaults.put("crate.opened", "Voce abriu {crate} e recebeu {reward}.");
        defaults.put("market.disabled", "O mercado de players esta desativado.");
        defaults.put("market.empty", "Nenhum anuncio ativo.");
        defaults.put("market.listed", "Anuncio #{id} criado por {price} {currency}.");
        defaults.put("market.limit", "Voce atingiu o limite de anuncios ativos.");
        defaults.put("market.bad_price", "Preco invalido.");
        defaults.put("market.no_item", "Segure o item que deseja anunciar na mao principal.");
        defaults.put("market.unknown", "Anuncio desconhecido: {id}.");
        defaults.put("market.own_listing", "Voce nao pode comprar seu proprio anuncio.");
        defaults.put("market.cancelled", "Anuncio #{id} cancelado.");
        defaults.put("market.bought", "Voce comprou {item} por {price} {currency}.");
        defaults.put("market.sold", "Seu anuncio #{id} foi vendido por {price} {currency}.");
        defaults.put("market.inventory_full", "Nao ha espaco suficiente no inventario para esse item.");
        defaults.put("market.header", "Anuncios ativos:");
        defaults.put("market.entry", "#{id} {item} x{count} | {price} {currency} | vendedor: {seller}");
        defaults.put("services.disabled", "Servicos pagos estao desativados.");
        defaults.put("services.cobblemon_required", "Este servico precisa do Cobblemon ativo no servidor.");
        defaults.put("services.no_pokemon", "Voce nao tem Pokemon no time.");
        defaults.put("services.heal_success", "Seu time foi curado por {price} {currency}. Saldo: {balance} {currency}.");
        defaults.put("services.view_paid", "Servico usado por {price} {currency}. Saldo: {balance} {currency}.");
        defaults.put("services.unavailable", "Este servico esta desativado.");
        defaults.put("pokeshow.disabled", "Compartilhamento de Pokemon esta desativado.");
        defaults.put("pokeshow.cobblemon_required", "Este comando precisa do Cobblemon ativo no servidor.");
        defaults.put("pokeshow.invalid_slot", "Use um slot de 1 a 6.");
        defaults.put("pokeshow.empty_slot", "Nao ha Pokemon nesse slot.");
        defaults.put("pokeshow.cooldown", "Aguarde {seconds}s para mostrar outro Pokemon.");
        defaults.put("pokeshow.paid", "Voce pagou {price} {currency} para mostrar seu Pokemon. Saldo: {balance} {currency}.");
        defaults.put("pokeshow.header", "{player} mostrou um Pokemon:");
        defaults.put("tpa.disabled", "Pedidos de teleporte estao desativados.");
        defaults.put("tpa.self", "Voce nao pode enviar pedido para si mesmo.");
        defaults.put("tpa.sent", "Pedido de teleporte enviado para {player}.");
        defaults.put("tpa.received", "{player} quer teleportar ate voce.");
        defaults.put("tpa.no_request", "Voce nao tem pedido de teleporte pendente.");
        defaults.put("tpa.expired", "Esse pedido de teleporte expirou.");
        defaults.put("tpa.declined", "Pedido de teleporte recusado.");
        defaults.put("tpa.declined_notify", "{player} recusou seu pedido de teleporte.");
        defaults.put("tpa.accepted", "Pedido aceito. Teleportando {player} ate voce.");
        defaults.put("tpa.teleported", "Voce foi teleportado ate {player}.");
        defaults.put("tpa.cooldown", "Aguarde {seconds}s para enviar outro pedido.");
        defaults.put("tpa.cross_dimension_blocked", "Teleporte entre dimensoes esta desativado.");
        defaults.put("rtp.disabled", "RTP esta desativado.");
        defaults.put("rtp.cooldown", "Voce podera usar /rtp novamente em {time}.");
        defaults.put("rtp.overworld_only", "RTP so pode ser usado no overworld.");
        defaults.put("rtp.failed", "Nao encontrei um local seguro para RTP. Tente novamente em instantes.");
        defaults.put("rtp.success", "Teleportado aleatoriamente para {x}, {y}, {z}.");
        defaults.put("vote.disabled", "Votacoes de limpeza estao desativadas.");
        defaults.put("vote.type_disabled", "Esse tipo de limpeza esta desativado.");
        defaults.put("vote.active", "Ja existe uma votacao em andamento. Use /vote status.");
        defaults.put("vote.cooldown", "Aguarde {time} para iniciar outra votacao.");
        defaults.put("vote.started", "{player} iniciou uma votacao para limpar {type}. Vote em {seconds}s.");
        defaults.put("vote.none", "Nao ha votacao em andamento.");
        defaults.put("vote.voted_yes", "Voce votou SIM.");
        defaults.put("vote.voted_no", "Voce votou NAO.");
        defaults.put("vote.status", "Votacao {type}: SIM {yes}, NAO {no}, online {online}, termina em {seconds}s.");
        defaults.put("vote.failed", "Votacao falhou. SIM {yes}, NAO {no}.");
        defaults.put("vote.passed", "Votacao aprovada para limpar {type}. Removidos: {removed}. SIM {yes}, NAO {no}.");
        defaults.put("pmarket.disabled", "Mercado de Pokemon esta desativado.");
        defaults.put("pmarket.cobblemon_required", "O mercado de Pokemon precisa do Cobblemon ativo.");
        defaults.put("pmarket.bad_price", "Preco invalido.");
        defaults.put("pmarket.limit", "Voce atingiu o limite de anuncios de Pokemon.");
        defaults.put("pmarket.empty_slot", "Nao ha Pokemon nesse slot.");
        defaults.put("pmarket.listed", "Pokemon anunciado como #{id} por {price} {currency}.");
        defaults.put("pmarket.empty", "Nenhum Pokemon anunciado.");
        defaults.put("pmarket.header", "Pokemon anunciados:");
        defaults.put("pmarket.entry", "#{id} {pokemon} | {price} {currency} | vendedor: {seller}");
        defaults.put("pmarket.unknown", "Anuncio de Pokemon desconhecido.");
        defaults.put("pmarket.own_listing", "Voce nao pode comprar seu proprio Pokemon.");
        defaults.put("pmarket.cancelled", "Anuncio #{id} cancelado e Pokemon devolvido.");
        defaults.put("pmarket.bought", "Voce comprou o Pokemon #{id} por {price} {currency}.");
        defaults.put("pmarket.sold", "Seu Pokemon #{id} foi vendido por {price} {currency}.");
        defaults.put("pmarket.delivery_failed", "Nao foi possivel entregar o Pokemon com seguranca.");
        defaults.put("raids.reward", "Voce recebeu {amount} {currency} pela raid {tier} ({victories} vitorias).");
        defaults.put("raids.key_reward", "Voce recebeu {amount} chave(s) {key} pela raid {tier}.");
        defaults.put("cobblemon.disabled", "Integracao Cobblemon desativada ou Cobblemon nao esta instalado.");
        defaults.put("cobblemon.enabled", "Integracao Cobblemon ativa.");
        defaults.put("cobblemon.reward", "Voce recebeu {amount} {currency}: {reason}.");
        defaults.put("cobblemon.reason.capture", "captura de Pokemon");
        defaults.put("cobblemon.reason.shiny_capture", "bonus de shiny");
        defaults.put("cobblemon.reason.wild_battle", "vitoria contra Pokemon selvagem");
        defaults.put("cobblemon.reason.evolution", "evolucao de Pokemon");
        defaults.put("cobblemon.reason.pokedex", "progresso da Pokedex");
        defaults.put("cobblemon.reason.berry", "colheita de berry");
        defaults.put("cobblemon.reason.apricorn", "colheita de apricorn");
        defaults.put("error.invalid_amount", "O valor precisa ser maior que zero.");
        defaults.put("error.invalid_set_amount", "O saldo nao pode ser negativo.");
        defaults.put("error.insufficient_funds", "Saldo insuficiente.");
        defaults.put("error.max_balance", "Essa operacao ultrapassaria o limite maximo de saldo.");
        defaults.put("error.overflow", "Valor alto demais para ser processado com seguranca.");
        defaults.put("error.multiple_players", "Informe exatamente um jogador.");
        return defaults;
    }

    private void migrateLegacyTeleportMessages() {
        if ("Pedidos de teleporte estao desativados.".equals(messages.get("rtp.disabled"))) {
            messages.put("rtp.disabled", "RTP esta desativado.");
        }
        if ("Aguarde {seconds}s para enviar outro pedido.".equals(messages.get("rtp.cooldown"))) {
            messages.put("rtp.cooldown", "Voce podera usar /rtp novamente em {time}.");
        }
    }
}
