# Testes Do /rtp

Arquivo: `config/pokeeconomy/teleport.json`

## Comandos

- `/rtp <player>`: pede para teleportar ate o player.
- `/rtp accept`: aceita o pedido pendente.
- `/rtp decline`: recusa o pedido pendente.
- `/rto decline`: alias tolerante para recusar.

## Testes Manuais

1. Player A roda `/rtp PlayerB`.
2. Player B recebe botoes clicaveis `[ACEITAR]` e `[RECUSAR]`.
3. Player B clica aceitar e Player A teleporta ate B.
4. Repetir e clicar recusar.
5. Testar expiracao apos `requestExpirySeconds`.
6. Testar cooldown.
7. Se `price` for maior que zero, confirmar desconto de coins.
