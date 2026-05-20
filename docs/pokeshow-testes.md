# Testes Do /pokeshow

Arquivo: `config/pokeeconomy/pokemon_display.json`

## Opcoes

- `enabled`: liga/desliga `/pokeshow`.
- `price`: custo em coins para mostrar o Pokemon.
- `cooldownSeconds`: cooldown por player.
- `audience`: `self`, `nearby` ou `global`.
- `nearbyRadius`: raio usado quando `audience` for `nearby`.
- `fields`: controla quais dados aparecem.

## Comando

- `/pokeshow <slot>`
- O slot vai de 1 a 6, seguindo o time do jogador.

## Testes Manuais

1. Ter pelo menos um Pokemon no time.
2. Rodar `/pokeshow 1`.
3. Confirmar que o preview aparece no chat.
4. Rodar de novo antes do cooldown e confirmar bloqueio.
5. Alterar `audience` para `self`, rodar `/eco reload` e testar.
6. Ativar `fields.ivs` e `fields.evs`, rodar `/eco reload` e confirmar se aparecem.
7. Configurar `price` acima do saldo e confirmar que o preview nao aparece.
