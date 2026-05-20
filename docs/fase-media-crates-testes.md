# Testes Manuais De Chaves E Crates

As chaves sao virtuais e salvas por UUID.

## Config

1. Inicie o servidor e confirme que `config/pokeeconomy/keys.json` foi criado.
2. Confirme as crates padrao `basic` e `rare`.
3. Configure `iconItemId` nas crates para trocar os icones das GUIs sem recompilar o mod.
4. Para Cobblemon, use IDs de registry como `cobblemon:poke_ball` apenas quando o Cobblemon estiver instalado no servidor.

## Comandos

1. Como OP, execute `/key give <player> basic 1`.
2. Como player, execute `/keys`.
3. Execute `/crate list`.
4. Execute `/crate open basic`.
5. Confirme que uma chave foi consumida e uma recompensa foi entregue.
6. Execute `/crate open basic` novamente sem chave e confirme bloqueio.

## GUI

1. Execute `/crate` ou `/crate gui`.
2. Passe o mouse nas crates para ver chave e recompensas.
3. Clique numa crate com chave disponivel.
4. Execute `/keys gui` ou `/keyring`.
5. Clique numa chave para abrir a primeira crate compativel.

## Critério De Conclusao

Crates estao concluidas quando chaves persistem, sao consumidas uma vez, recompensas respeitam inventario/saldo maximo e nao duplicam coins ou itens.
