# Testes Manuais Do Player Market

O player market usa escrow persistente: o item sai do inventario do vendedor no anuncio e fica salvo no mundo ate compra ou cancelamento.

## Config

1. Inicie o servidor e confirme que `config/pokeeconomy/market.json` foi criado.
2. Ajuste, se quiser:
   - `enabled`
   - `maxListingsPerPlayer`
   - `listingFee`
   - `maxListingPrice`

## Fluxo Com Um Player

1. Segure um item na mao principal.
2. Execute `/market sell 100`.
3. Confirme que o item saiu da mao.
4. Execute `/market listings`.
5. Execute `/market cancel <id>`.
6. Confirme que o item voltou ao inventario.

## Fluxo Com Dois Players

1. Player A segura um item e executa `/market sell 100`.
2. Player B executa `/market` ou `/market buy <id>`.
3. Confirme que:
   - Player B recebeu o item.
   - Player B perdeu coins.
   - Player A recebeu coins.
   - O anuncio sumiu.

## GUI

1. Execute `/market`.
2. Passe o mouse nos anuncios para ver preco, vendedor e ID.
3. Clique em anuncio de outro player para comprar.
4. Clique no proprio anuncio para cancelar.

## Ajuda

1. Execute `/help economy`.
2. Execute `/help economy pt_br`.
3. Execute `/help economy en_us`.

## Critério De Conclusao

O market esta aprovado quando compra/cancelamento nao duplica item, nao perde item, persiste em restart e respeita saldo, inventario cheio e limite de anuncios.
