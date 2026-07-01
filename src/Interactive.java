import java.util.Scanner;

public class Interactive {

    private static final TwoThreeTree<Integer, String> arvore = new TwoThreeTree<>();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        limparTela();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     Árvore 2-3 — Modo Interativo        ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("  Chaves: números inteiros.");
        System.out.println("  O valor armazenado é gerado automaticamente.");

        while (true) {
            System.out.println();
            imprimirArvore();
            System.out.println("  Tamanho: " + arvore.size() + " chave(s)");
            System.out.println();
            System.out.println("  ┌─ Opções ──────────────────────┐");
            System.out.println("  │  [1] Inserir chave             │");
            System.out.println("  │  [2] Remover chave             │");
            System.out.println("  │  [3] Buscar chave              │");
            System.out.println("  │  [0] Sair                      │");
            System.out.println("  └────────────────────────────────┘");
            System.out.print("  Escolha: ");

            String opcao = sc.nextLine().trim();

            switch (opcao) {
                case "1" -> inserir();
                case "2" -> remover();
                case "3" -> buscar();
                case "0" -> {
                    System.out.println("\n  Encerrando. Até mais!");
                    return;
                }
                default  -> System.out.println("  Opção inválida. Digite 1, 2, 3 ou 0.");
            }
        }
    }

    // -------------------------------------------------------------------------

    private static void inserir() {
        System.out.print("  Chave a inserir: ");
        Integer chave = lerInteiro();
        if (chave == null) return;

        boolean jaExistia = arvore.contains(chave);
        String valor = "val" + chave;
        arvore.put(chave, valor);

        if (jaExistia) {
            System.out.println("  -> Chave " + chave + " já existia — valor atualizado.");
        } else {
            System.out.println("  -> Chave " + chave + " inserida com sucesso.");
        }
    }

    private static void remover() {
        if (arvore.isEmpty()) {
            System.out.println("  A árvore está vazia.");
            return;
        }
        System.out.print("  Chave a remover: ");
        Integer chave = lerInteiro();
        if (chave == null) return;

        if (!arvore.contains(chave)) {
            System.out.println("  -> Chave " + chave + " não existe na árvore.");
            return;
        }
        arvore.delete(chave);
        System.out.println("  -> Chave " + chave + " removida com sucesso.");
    }

    private static void buscar() {
        System.out.print("  Chave a buscar: ");
        Integer chave = lerInteiro();
        if (chave == null) return;

        String valor = arvore.get(chave);
        if (valor != null) {
            System.out.println("  -> Encontrada! Chave: " + chave + "  |  Valor: " + valor);
        } else {
            System.out.println("  -> Chave " + chave + " não encontrada.");
        }
    }

    // -------------------------------------------------------------------------

    private static void imprimirArvore() {
        if (arvore.isEmpty()) {
            System.out.println("  (árvore vazia)");
            return;
        }
        arvore.printTree();
    }

    private static Integer lerInteiro() {
        String linha = sc.nextLine().trim();
        try {
            return Integer.parseInt(linha);
        } catch (NumberFormatException e) {
            System.out.println("  Entrada inválida. Digite um número inteiro.");
            return null;
        }
    }

    private static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
