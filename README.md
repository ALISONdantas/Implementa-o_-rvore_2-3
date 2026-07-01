# Implementação de Árvore 2-3 — PAA / EDA

Implementação de uma **Árvore 2-3** em Java, desenvolvida como trabalho extra da disciplina de Projeto e Análise de Algoritmos (PAA) / Estrutura de Dados Avançada (EDA) no curso de Ciência da Computação da UFC.

## Objetivo

Preencher a lacuna prática sobre estruturas de dados balanceadas, uma vez que a teoria da Árvore 2-3 foi discutida em sala mas sua implementação não foi exigida na Avaliação 01.

A implementação segue a interface **ST (Symbol Table)**, focando nas operações essenciais de balanceamento: divisão (*split*) na inserção e rotação/fusão (*merge*) na remoção.

## Estrutura dos Arquivos

```
src/
├── ST.java           # Interface ST<Key, Value>
├── TwoThreeTree.java # Implementação da Árvore 2-3
└── Interactive.java  # Modo interativo com menu
```

## Funcionalidades (Interface ST)

- `put(Key, Value)` — inserção com split de baixo para cima
- `get(Key)` — busca em O(log n)
- `contains(Key)` — verificação de existência
- `delete(Key)` — remoção com rotação ou fusão em cascata
- `isEmpty()` / `size()` — utilitários de estado
- `printTree()` — impressão visual da estrutura

## Como Compilar e Executar

**Pré-requisito:** Java 17 ou superior.

```bash
cd src
javac ST.java TwoThreeTree.java Interactive.java
java Interactive
```

### Opções do menu

| Tecla | Ação |
|-------|------|
| `1` | Inserir uma chave |
| `2` | Remover uma chave |
| `3` | Buscar uma chave |
| `0` | Sair |

A árvore é impressa automaticamente após cada operação.

## Exemplo de Saída

```
=== Árvore 2-3 ===
└── [4]
    ├── [2]
    │   ├── [1]
    │   └── [3]
    └── [6]
        ├── [5]
        └── [7]
==================
```

- `[x]` → nó-2 (uma chave, dois filhos)
- `[x | y]` → nó-3 (duas chaves, três filhos)
- Todas as folhas estão sempre na mesma profundidade
