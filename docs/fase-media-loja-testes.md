# Testes Manuais Da Loja Inicial

Use um servidor dedicado Fabric 1.21.1 com o mod carregado.

## Config

1. Inicie o servidor e confirme que `config/pokeeconomy/shops.json` foi criado.
2. Confirme que a loja padrao contem `apple`, `bread`, `carrot`, `wheat` e `iron_ingot`.
3. Para Cobblemon, adicione entradas com IDs como `cobblemon:poke_ball` apenas quando Cobblemon estiver instalado.

## Comandos

1. Execute `/shop list`.
2. Com saldo suficiente, execute `/shop buy apple 1`.
3. Confirme que o item entrou no inventario e o saldo diminuiu.
4. Execute `/shop sell apple 1`.
5. Confirme que o item saiu do inventario e o saldo aumentou.

## Validacoes

1. Tente comprar sem saldo suficiente.
2. Tente vender um item que nao existe no inventario.
3. Tente uma quantidade maior que `maxTransactionQuantity`.
4. Encha o inventario e tente comprar outro item.
5. Configure um item inexistente e confirme que ele nao quebra o servidor.

## Critério De Conclusao

A loja inicial esta concluida quando compra e venda funcionam sem duplicar item, sem gerar saldo negativo, respeitando saldo maximo, inventario cheio e config.
