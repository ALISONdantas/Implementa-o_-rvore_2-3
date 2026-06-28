# Implementação de Árvore 2-3 — Estrutura de Dados Avançada (EDA)

Este repositório contém o desenvolvimento prático de uma **Árvore 2-3** desenvolvido em Java como trabalho extra para a disciplina de Estrutura de Dados Avançada (EDA) no curso de Ciência da Computação da UFC.

## 🎯 Objetivo do Projeto
O principal objetivo deste trabalho é preencher a lacuna prática sobre estruturas de dados balanceadas complexas, uma vez que a teoria da Árvore 2-3 foi discutida em sala de aula, mas sua implementação não foi exigida na Avaliação 01.

Para simplificar a modelagem e focar estritamente nas operações essenciais de balanceamento, divisão (*split*) e fusão (*merge*), a estrutura foi desenvolvida implementando os métodos da interface **ST (Symbol Table)** em vez da interface ponderada `OrderedST`.



## 🛠️ Funcionalidades Implementadas (Interface ST)
- `put(Key key, Value val)`: Inserção de chaves com lógica de divisão de nós de baixo para cima (*split*).
- `get(Key key)`: Busca eficiente navegando por nós-2 e nós-3.
- `contains(Key key)`: Verificação de existência de uma chave.
- `delete(Key key)`: Remoção tratando subfluxos por meio de fusões ou rotações.
- `isEmpty()` e `size()`: Métodos utilitários de estado da árvore.

## 🚀 Como Executar os Testes
(Deixe este espaço para colocar as instruções de como rodar a sua classe Main mais à frente)
