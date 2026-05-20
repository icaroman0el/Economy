# Testes Manuais Da Fase Inicial

Use um servidor dedicado Fabric 1.21.1 com pelo menos dois jogadores.

## Boot E Persistência

1. Inicie o servidor com o mod.
2. Confirme que `config/pokeeconomy/economy.json` e `messages.json` foram criados.
3. Entre com um jogador e execute `/bal`.
4. Reinicie o servidor e confirme que o saldo permanece igual.

## Comandos De Player

1. Execute `/bal` e `/balance`.
2. Com dois jogadores online, execute `/pay <player> 10`.
3. Tente `/pay <seu_nome> 10`.
4. Tente pagar mais do que o saldo atual.
5. Defina `allowPay` como `false`, reinicie e confirme que `/pay` é bloqueado.

## Comandos Admin

1. Como OP, execute `/eco give <player> 100`.
2. Execute `/eco take <player> 50`.
3. Execute `/eco set <player> 0`.
4. Remova OP e confirme que os comandos `/eco` não ficam disponíveis.

## Validações

1. Teste valores `0`, negativos e extremamente grandes.
2. Configure `maxBalance` e tente ultrapassar o limite via `/pay` e `/eco give`.
3. Tente usar um player inexistente.
4. Confirme que nenhum fluxo gera saldo negativo.

## Critério De Conclusão

A fase inicial está concluída quando os saldos persistem entre reinícios, todos os comandos respondem corretamente, permissões admin são respeitadas e nenhum teste manual cria saldo inválido.
