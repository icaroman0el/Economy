# PokeEconomy

Economia modular para Minecraft Fabric 1.21.1, preparada para integração futura com Cobblemon.

Esta versão implementa apenas a Fase Inicial do plano:

- saldo por player usando UUID;
- persistência no mundo via `PersistentState`;
- comandos `/bal`, `/balance`, `/pay`, `/baltop` e `/eco give|take|set`;
- configs em `config/pokeeconomy/economy.json` e `config/pokeeconomy/messages.json`;
- permissões administrativas por nível OP;
- validações contra saldo negativo, overflow, pagamento para si mesmo e limite máximo opcional.
- loja configurável inicial com `/shop list`, `/shop buy <id> [quantidade]` e `/shop sell <id> [quantidade]`.
- missões diárias/semanais genéricas com `/quest list` e `/quest claim <id>`.
- GUIs server-side: `/shop`, `/shop gui`, `/market`, `/quest` e `/quest gui`.
- chaves e crates virtuais com `/keys`, `/keys gui`, `/keyring`, `/key give|take`, `/crate list`, `/crate open <id>` e `/crate gui`; ícones e recompensas ficam em `keys.json`.
- mercado de itens entre jogadores com escrow persistente: `/market`, `/market sell <price>`, `/market buy <id>`, `/market cancel <id>`.
- ajuda localizada: `/help economy`, `/help economy pt_br`, `/help economy en_us` e `/ecohelp`.

## Build

O projeto exige Java 21.

```bash
./gradlew build
```

No Windows:

```powershell
.\gradlew.bat build
```

## Config

Os arquivos são criados automaticamente na primeira inicialização do servidor:

- `config/pokeeconomy/economy.json`
- `config/pokeeconomy/messages.json`
- `config/pokeeconomy/shops.json`
- `config/pokeeconomy/quests.json`
- `config/pokeeconomy/keys.json`
- `config/pokeeconomy/market.json`

Itens Cobblemon podem ser adicionados em `shops.json` pelo ID de registry, por exemplo `cobblemon:poke_ball`, desde que o Cobblemon esteja instalado no servidor.

## Próximas fases

Lojas, missões, chaves, logs configuráveis e integração Cobblemon profunda ainda não foram implementados. A estrutura de pacotes foi preparada para esses módulos entrarem depois.
