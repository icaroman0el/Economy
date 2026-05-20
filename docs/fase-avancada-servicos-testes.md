# Testes Dos Servicos Pagos

## Config

Arquivo: `config/pokeeconomy/services.json`

- `enabled`: liga/desliga todos os servicos.
- `healParty.enabled`: liga/desliga cura paga do time.
- `healParty.price`: preco para curar.
- `viewIvs.enabled`: liga/desliga visualizacao de IVs.
- `viewIvs.price`: preco para visualizar IVs de um Pokemon.
- `viewEvs.enabled`: liga/desliga visualizacao de EVs.
- `viewEvs.price`: preco para visualizar EVs de um Pokemon.
- `iconItemId`: item usado como icone na GUI.
- `title`: texto do botao na GUI.

Use `/eco reload` depois de alterar JSON.

## Comandos

- `/services`: abre GUI principal.
- `/service`: alias da GUI principal.
- `/services heal`: cura time sem GUI.
- `/services ivs`: abre selecao de Pokemon para IVs.
- `/services evs`: abre selecao de Pokemon para EVs.

## Testes Manuais

1. Entrar com Cobblemon ativo e rodar `/services`.
2. Clicar em curar time e confirmar desconto de coins.
3. Abrir IVs, escolher Pokemon e confirmar valores no chat.
4. Abrir EVs, escolher Pokemon e confirmar valores no chat.
5. Deixar saldo insuficiente e confirmar que nada e cobrado/aplicado.
6. Desativar um servico em `services.json`, rodar `/eco reload` e confirmar botao bloqueado/acao negada.
7. Desativar `enabled`, rodar `/eco reload` e confirmar `/services` bloqueado.
