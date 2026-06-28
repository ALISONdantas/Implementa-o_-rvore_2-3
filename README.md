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

## 🚀 Como Compilar e Executar

### Pré-requisitos
- Java 17 ou superior (`java -version` para verificar)

### Compilação

Na raiz do repositório, compile todos os arquivos `.java` da pasta `src/`:

```bash
javac src/ST.java src/TwoThreeTree.java src/Main.java
```

### Executar a bateria de testes (Fase 5)

```bash
java -cp src Main
```

A saída cobre quatro cenários:

| Cenário | O que valida |
|---------|-------------|
| 1 — Inserção crescente | Árvore não vira lista; balanceamento após splits |
| 2 — Inserção decrescente | Estrutura idêntica ao cenário 1 |
| 3 — 100 chaves aleatórias | Todas as buscas corretas; atualização não altera `size` |
| 4 — Remoção | Rotação, fusão em cascata, redução de altura e esvaziamento completo |

### Estrutura dos arquivos

```
src/
├── ST.java           # Interface ST<Key, Value>
├── TwoThreeTree.java # Implementação da Árvore 2-3
└── Main.java         # Bateria de testes (Fase 5)
```
