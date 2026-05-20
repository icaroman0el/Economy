# Testes Do Mercado Pokemon

Arquivo: `config/pokeeconomy/pokemon_market.json`

## Comandos

- `/pmarket`: abre a GUI do mercado.
- `/pmarket gui`: abre a GUI do mercado.
- `/pmarket list`: lista anuncios.
- `/pmarket sell <slot 1-6> <preco>`: anuncia um Pokemon do time.
- `/pmarket preview <id>`: mostra detalhes do Pokemon anunciado.
- `/pmarket buy <id>`: compra um Pokemon.
- `/pmarket cancel <id>`: cancela seu anuncio e devolve o Pokemon.

## Regras De Seguranca

- O Pokemon e removido do time ao anunciar.
- O Pokemon fica em escrow persistente no mundo.
- Comprar remove o anuncio apenas depois de entregar ao comprador.
- Cancelar remove o anuncio apenas depois de devolver ao vendedor.
- Vendedor pode estar offline; recebe coins por UUID.

## Testes Manuais

1. Ter Pokemon no slot 1.
2. Rodar `/pmarket sell 1 500`.
3. Confirmar que o Pokemon saiu do time.
4. Rodar `/pmarket` e `/pmarket preview 1`.
5. Na GUI, clicar com botao direito/shift-click no anuncio e confirmar preview no chat.
6. Na GUI, clicar com botao esquerdo no proprio anuncio e confirmar cancelamento.
7. Reiniciar o servidor e confirmar que o anuncio continua.
8. Rodar `/pmarket cancel 1` e confirmar que o Pokemon voltou.
9. Com dois players, anunciar com um e comprar com outro.
10. Conferir logs de `POKEMON_MARKET_BUY` e `POKEMON_MARKET_SELL`.
