# Testes da Integracao Cobblemon

## Configs geradas

- `config/pokeeconomy/cobblemon.json`: recompensas automaticas e progresso de quests.
- `config/pokeeconomy/shops.json`: itens vendaveis/compraveis por ID de registry.
- `config/pokeeconomy/quests.json`: objetivos podem usar os tipos abaixo.
- `/eco reload`: recarrega JSONs sem reiniciar o servidor.

## `cobblemon.json`

Cada evento em `events` possui:

- `enabled`: liga/desliga o evento.
- `coins`: quantidade de coins entregue.
- `updateQuestProgress`: define se esse evento conta progresso de quest.
- `questObjectiveType`: tipo de objetivo enviado ao sistema de quests.
- `questTarget`: alvo enviado a quests. Use `*`, um alvo fixo, ou variaveis como `$species`, `$berry`, `$apricorn` e `$event`.
- `questProgress`: progresso por evento. Use `0` para usar a quantidade do evento, como numero de drops em berry.
- `reasonMessageKey`: chave de mensagem exibida ao player.

## Objetivos de quest Cobblemon

- `COBBLEMON_CAPTURE`: target `*` ou especie em showdown id, exemplo `pikachu`.
- `COBBLEMON_CAPTURE_SHINY`: target `*` ou especie.
- `COBBLEMON_WILD_BATTLE_WIN`: target `*`.
- `COBBLEMON_EVOLVE`: target `*` ou especie evoluida.
- `COBBLEMON_POKEDEX_PROGRESS`: target `*`.
- `COBBLEMON_BERRY_HARVEST`: target `*` ou berry, exemplo `oran`.
- `COBBLEMON_APRICORN_HARVEST`: target `*`, `red`, `blue`, `green`, `pink`, `black`, `white` ou `yellow`.

## Teste em servidor real com Cobblemon

1. Coloque `pokeeconomy-0.1.0.jar` em `mods/`.
2. Mantenha Cobblemon 1.7.3+1.21.1 e Fabric API instalados.
3. Inicie com Java 21.
4. Rode `/eco cobblemon`; deve responder que a integracao esta ativa.
5. Capture um Pokemon e confirme ganho de coins.
6. Vença uma batalha contra Pokemon selvagem e confirme ganho de coins.
7. Evolua um Pokemon e confirme ganho de coins.
8. Colha berry/apricorn e confirme progresso/recompensa se habilitados.
9. Reinicie o servidor e confirme que saldos e progresso de quests persistem.

## Observacao dev

No `runServer` do Loom, Cobblemon pode falhar por remapeamento/Kotlin reflection em ambiente de desenvolvimento. O teste confiavel da integracao deve ser feito em servidor Fabric normal, com jars reais na pasta `mods`.
