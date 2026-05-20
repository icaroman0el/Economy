# Testes Manuais Das Missoes Iniciais

As missoes iniciais sao genericas e nao dependem da API do Cobblemon.

## Config

1. Inicie o servidor e confirme que `config/pokeeconomy/quests.json` foi criado.
2. Confirme as missoes padrao:
   - `daily_sell_apples`: vender 5 entradas `apple` da loja.
   - `weekly_sell_wheat`: vender 32 entradas `wheat` da loja.

## Comandos

1. Execute `/quest list`.
2. Venda itens pela loja, por exemplo `/shop sell apple 5`.
3. Confirme que `/quest list` mostra progresso atualizado.
4. Execute `/quest claim daily_sell_apples`.
5. Confirme saldo e item de recompensa.

## Validacoes

1. Tente coletar recompensa antes de completar.
2. Tente coletar a mesma recompensa duas vezes no mesmo periodo.
3. Encha o inventario e tente coletar recompensa com item.
4. Configure uma recompensa com item inexistente e confirme que o erro nao quebra o servidor.

## Critério De Conclusao

Missoes estao concluidas quando progresso persiste, reseta por periodo, recompensa uma unica vez por periodo e nao duplica coins ou itens.
