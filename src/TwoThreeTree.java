public class TwoThreeTree<Key extends Comparable<Key>, Value> implements ST<Key, Value> {

    // =========================================================================
    // FASE 1 — Modelagem do Nó
    // =========================================================================

    private class Node {
        int numKeys;       // 1 = nó-2, 2 = nó-3
        Key   key1, key2;
        Value val1, val2;
        Node  left, mid, right;

        Node(Key k, Value v) {
            this.key1    = k;
            this.val1    = v;
            this.numKeys = 1;
        }

        boolean isLeaf()      { return left == null; }
        boolean isTwoNode()   { return numKeys == 1; }
        boolean isThreeNode() { return numKeys == 2; }
    }

    // Carrega a chave promovida + dois filhos resultantes de um split
    private class SplitResult {
        Key   promotedKey;
        Value promotedVal;
        Node  left;   // filho com as chaves menores
        Node  right;  // filho com as chaves maiores

        SplitResult(Key k, Value v, Node l, Node r) {
            this.promotedKey = k;
            this.promotedVal = v;
            this.left        = l;
            this.right       = r;
        }
    }

    private Node    root;
    private int     size;
    private boolean updateHappened; // sinaliza put de atualização (não incrementa size)
    private boolean underflow;      // true: filho retornou seu único filho sobrevivente

    // =========================================================================
    // FASE 2 — Busca
    // =========================================================================

    @Override
    public Value get(Key key) {
        if (key == null) throw new IllegalArgumentException("Chave não pode ser nula");
        return get(root, key);
    }

    private Value get(Node x, Key key) {
        if (x == null) return null;

        int cmp1 = key.compareTo(x.key1);
        if (cmp1 == 0) return x.val1;

        if (x.isTwoNode()) {
            return cmp1 < 0 ? get(x.left, key) : get(x.mid, key);
        }

        // nó-3
        int cmp2 = key.compareTo(x.key2);
        if (cmp2 == 0) return x.val2;
        if (cmp1 < 0)  return get(x.left, key);
        if (cmp2 < 0)  return get(x.mid,  key);
        return get(x.right, key);
    }

    @Override
    public boolean contains(Key key) {
        return get(key) != null;
    }

    // =========================================================================
    // FASE 3 — Inserção
    // =========================================================================

    @Override
    public void put(Key key, Value val) {
        if (key == null) throw new IllegalArgumentException("Chave não pode ser nula");

        if (root == null) {
            root = new Node(key, val);
            size++;
            return;
        }

        updateHappened = false;
        SplitResult sr = insert(root, key, val);

        if (sr != null) {
            // Passo 3.4: a raiz foi dividida — cria nova raiz nó-2
            Node newRoot  = new Node(sr.promotedKey, sr.promotedVal);
            newRoot.left  = sr.left;
            newRoot.mid   = sr.right;
            root          = newRoot;
        }

        if (!updateHappened) size++;
    }

    /**
     * Desce recursivamente até a folha e insere.
     * Retorna null quando nenhum split ocorreu.
     * Retorna um SplitResult quando o nó ficou cheio e precisou ser dividido:
     *   a chave promovida e os dois novos filhos sobem para o pai absorver.
     */
    private SplitResult insert(Node x, Key key, Value val) {
        if (x.isLeaf()) {
            return insertLeaf(x, key, val);
        }

        // --- Nó-2 interno ---
        if (x.isTwoNode()) {
            int cmp1 = key.compareTo(x.key1);
            if (cmp1 == 0) { x.val1 = val; updateHappened = true; return null; }

            SplitResult sr;
            if (cmp1 < 0) {
                sr = insert(x.left, key, val);
                if (sr == null) return null;
                // Filho esquerdo dividiu: promovido < x.key1
                // x vira nó-3: [promovido | key1] com filhos [sr.left, sr.right, antigo mid]
                x.key2 = x.key1;   x.val2 = x.val1;
                x.key1 = sr.promotedKey; x.val1 = sr.promotedVal;
                x.numKeys = 2;
                x.right = x.mid;
                x.mid   = sr.right;
                x.left  = sr.left;
            } else {
                sr = insert(x.mid, key, val);
                if (sr == null) return null;
                // Filho central dividiu: promovido > x.key1
                // x vira nó-3: [key1 | promovido] com filhos [antigo left, sr.left, sr.right]
                x.key2 = sr.promotedKey; x.val2 = sr.promotedVal;
                x.numKeys = 2;
                x.mid   = sr.left;
                x.right = sr.right;
            }
            return null;
        }

        // --- Nó-3 interno ---
        int cmp1 = key.compareTo(x.key1);
        int cmp2 = key.compareTo(x.key2);
        if (cmp1 == 0) { x.val1 = val; updateHappened = true; return null; }
        if (cmp2 == 0) { x.val2 = val; updateHappened = true; return null; }

        SplitResult sr;
        if (cmp1 < 0) {
            sr = insert(x.left, key, val);
            if (sr == null) return null;
            // Nó-4 virtual: [sr.promoted | key1 | key2] — divide no meio (key1)
            Node newLeft  = new Node(sr.promotedKey, sr.promotedVal);
            newLeft.left  = sr.left;
            newLeft.mid   = sr.right;
            Node newRight = new Node(x.key2, x.val2);
            newRight.left = x.mid;
            newRight.mid  = x.right;
            return new SplitResult(x.key1, x.val1, newLeft, newRight);

        } else if (cmp2 < 0) {
            sr = insert(x.mid, key, val);
            if (sr == null) return null;
            // Nó-4 virtual: [key1 | sr.promoted | key2] — divide no meio (sr.promoted)
            Node newLeft  = new Node(x.key1, x.val1);
            newLeft.left  = x.left;
            newLeft.mid   = sr.left;
            Node newRight = new Node(x.key2, x.val2);
            newRight.left = sr.right;
            newRight.mid  = x.right;
            return new SplitResult(sr.promotedKey, sr.promotedVal, newLeft, newRight);

        } else {
            sr = insert(x.right, key, val);
            if (sr == null) return null;
            // Nó-4 virtual: [key1 | key2 | sr.promoted] — divide no meio (key2)
            Node newLeft  = new Node(x.key1, x.val1);
            newLeft.left  = x.left;
            newLeft.mid   = x.mid;
            Node newRight = new Node(sr.promotedKey, sr.promotedVal);
            newRight.left = sr.left;
            newRight.mid  = sr.right;
            return new SplitResult(x.key2, x.val2, newLeft, newRight);
        }
    }

    /**
     * Inserção diretamente na folha.
     * Nó-2 → absorve a chave e vira nó-3 (sem split).
     * Nó-3 → ordena as 3 chaves, cria dois nós-2 e promove a do meio.
     */
    private SplitResult insertLeaf(Node x, Key key, Value val) {
        int cmp1 = key.compareTo(x.key1);

        if (x.isTwoNode()) {
            if (cmp1 == 0) { x.val1 = val; updateHappened = true; return null; }
            if (cmp1 < 0) {
                x.key2 = x.key1; x.val2 = x.val1;
                x.key1 = key;    x.val1 = val;
            } else {
                x.key2 = key; x.val2 = val;
            }
            x.numKeys = 2;
            return null;
        }

        // Nó-3: split
        int cmp2 = key.compareTo(x.key2);
        if (cmp1 == 0) { x.val1 = val; updateHappened = true; return null; }
        if (cmp2 == 0) { x.val2 = val; updateHappened = true; return null; }

        // Ordena as 3 chaves
        Key   k1, k2, k3;
        Value v1, v2, v3;
        if (cmp1 < 0) {
            k1 = key;    v1 = val;
            k2 = x.key1; v2 = x.val1;
            k3 = x.key2; v3 = x.val2;
        } else if (cmp2 < 0) {
            k1 = x.key1; v1 = x.val1;
            k2 = key;    v2 = val;
            k3 = x.key2; v3 = x.val2;
        } else {
            k1 = x.key1; v1 = x.val1;
            k2 = x.key2; v2 = x.val2;
            k3 = key;    v3 = val;
        }

        Node leftLeaf  = new Node(k1, v1);  // sem filhos
        Node rightLeaf = new Node(k3, v3);  // sem filhos
        return new SplitResult(k2, v2, leftLeaf, rightLeaf);
    }

    // =========================================================================
    // FASE 4 — Remoção
    // =========================================================================

    @Override
    public void delete(Key key) {
        if (key == null) throw new IllegalArgumentException("Chave não pode ser nula");
        if (root == null || !contains(key)) return;

        underflow = false;
        root = delete(root, key);
        underflow = false; // garante estado limpo após tratar a raiz
        size--;
    }

    /**
     * Remove key da subárvore x.
     *
     * Retorno quando underflow=false: nó atualizado válido.
     * Retorno quando underflow=true : filho sobrevivente (pode ser null em folha).
     *   → O pai usará esse valor no merge para recompor os ponteiros de filho.
     */
    private Node delete(Node x, Key key) {
        if (x.isLeaf()) return deleteFromLeaf(x, key);

        int cmp1 = key.compareTo(x.key1);

        // --- Nó-2 interno ---
        if (x.isTwoNode()) {
            Node rem;
            if (cmp1 == 0) {
                // Chave está neste nó: substitui pelo predecessor (máx da subárv. esquerda)
                x.key1 = maxKey(x.left);
                x.val1 = maxVal(x.left);
                rem = delete(x.left, x.key1);
                if (underflow) return fix2Left(x, rem);
                x.left = rem;
            } else if (cmp1 < 0) {
                rem = delete(x.left, key);
                if (underflow) return fix2Left(x, rem);
                x.left = rem;
            } else {
                rem = delete(x.mid, key);
                if (underflow) return fix2Mid(x, rem);
                x.mid = rem;
            }
            return x;
        }

        // --- Nó-3 interno ---
        int cmp2 = key.compareTo(x.key2);
        Node rem;
        if (cmp1 == 0) {
            x.key1 = maxKey(x.left);
            x.val1 = maxVal(x.left);
            rem = delete(x.left, x.key1);
            if (underflow) return fix3Left(x, rem);
            x.left = rem;
        } else if (cmp2 == 0) {
            x.key2 = maxKey(x.mid);
            x.val2 = maxVal(x.mid);
            rem = delete(x.mid, x.key2);
            if (underflow) return fix3Mid(x, rem);
            x.mid = rem;
        } else if (cmp1 < 0) {
            rem = delete(x.left, key);
            if (underflow) return fix3Left(x, rem);
            x.left = rem;
        } else if (cmp2 < 0) {
            rem = delete(x.mid, key);
            if (underflow) return fix3Mid(x, rem);
            x.mid = rem;
        } else {
            rem = delete(x.right, key);
            if (underflow) return fix3Right(x, rem);
            x.right = rem;
        }
        return x;
    }

    /** Remove key de uma folha. Nó-3 → nó-2 (ok). Nó-2 → sinaliza underflow. */
    private Node deleteFromLeaf(Node x, Key key) {
        if (x.isThreeNode()) {
            if (key.compareTo(x.key1) == 0) { x.key1 = x.key2; x.val1 = x.val2; }
            // se key == key2, apenas descarta (numKeys já vai para 1)
            x.numKeys = 1; x.key2 = null; x.val2 = null;
            underflow = false;
            return x;
        }
        underflow = true;
        return null;
    }

    /** Retorna a maior chave da subárvore x. */
    private Key maxKey(Node x) {
        if (x.isLeaf()) return x.isThreeNode() ? x.key2 : x.key1;
        return maxKey(x.isThreeNode() ? x.right : x.mid);
    }

    /** Retorna o valor associado à maior chave da subárvore x. */
    private Value maxVal(Node x) {
        if (x.isLeaf()) return x.isThreeNode() ? x.val2 : x.val1;
        return maxVal(x.isThreeNode() ? x.right : x.mid);
    }

    // --- Correções para pai 2-nó ---

    /**
     * Pai x (2-nó) teve filho ESQUERDO com underflow; rem = filho sobrevivente.
     * Irmão = x.mid.
     */
    private Node fix2Left(Node x, Node rem) {
        Node sib = x.mid;
        if (sib.isThreeNode()) {
            // Rotação: cede o filho mais à esquerda do irmão para o lado esquerdo
            Node newLeft = new Node(x.key1, x.val1);
            newLeft.left = rem;
            newLeft.mid  = sib.left;
            x.key1 = sib.key1; x.val1 = sib.val1;
            sib.key1 = sib.key2; sib.val1 = sib.val2;
            sib.numKeys = 1; sib.key2 = null; sib.val2 = null;
            sib.left = sib.mid; sib.mid = sib.right; sib.right = null;
            x.left = newLeft;
            underflow = false;
            return x;
        }
        // Fusão: [rem | x.key1 | sib] → 3-nó; x perde sua única chave → underflow sobe
        Node merged   = new Node(x.key1, x.val1);
        merged.key2   = sib.key1; merged.val2 = sib.val1;
        merged.numKeys = 2;
        merged.left   = rem;
        merged.mid    = sib.left;
        merged.right  = sib.mid;
        underflow = true;
        return merged; // filho sobrevivente de x
    }

    /**
     * Pai x (2-nó) teve filho CENTRAL com underflow; rem = filho sobrevivente.
     * Irmão = x.left.
     */
    private Node fix2Mid(Node x, Node rem) {
        Node sib = x.left;
        if (sib.isThreeNode()) {
            // Rotação: cede o filho mais à direita do irmão para o lado central
            Node newMid = new Node(x.key1, x.val1);
            newMid.left = sib.right;
            newMid.mid  = rem;
            x.key1 = sib.key2; x.val1 = sib.val2;
            sib.numKeys = 1; sib.key2 = null; sib.val2 = null; sib.right = null;
            x.mid = newMid;
            underflow = false;
            return x;
        }
        // Fusão: [sib | x.key1 | rem] → 3-nó
        Node merged   = new Node(sib.key1, sib.val1);
        merged.key2   = x.key1; merged.val2 = x.val1;
        merged.numKeys = 2;
        merged.left   = sib.left;
        merged.mid    = sib.mid;
        merged.right  = rem;
        underflow = true;
        return merged;
    }

    // --- Correções para pai 3-nó ---

    /**
     * Pai x (3-nó) teve filho ESQUERDO com underflow; rem = filho sobrevivente.
     * Irmão preferencial = x.mid.
     */
    private Node fix3Left(Node x, Node rem) {
        Node sib = x.mid;
        if (sib.isThreeNode()) {
            // Rotação via irmão central
            Node newLeft = new Node(x.key1, x.val1);
            newLeft.left = rem;
            newLeft.mid  = sib.left;
            x.key1 = sib.key1; x.val1 = sib.val1;
            sib.key1 = sib.key2; sib.val1 = sib.val2;
            sib.numKeys = 1; sib.key2 = null; sib.val2 = null;
            sib.left = sib.mid; sib.mid = sib.right; sib.right = null;
            x.left = newLeft;
        } else {
            // Fusão: [rem | x.key1 | sib] → 3-nó; x perde key1, vira 2-nó (ainda válido)
            Node merged   = new Node(x.key1, x.val1);
            merged.key2   = sib.key1; merged.val2 = sib.val1;
            merged.numKeys = 2;
            merged.left   = rem;
            merged.mid    = sib.left;
            merged.right  = sib.mid;
            x.key1 = x.key2; x.val1 = x.val2;
            x.numKeys = 1; x.key2 = null; x.val2 = null;
            x.left = merged; x.mid = x.right; x.right = null;
        }
        underflow = false;
        return x;
    }

    /**
     * Pai x (3-nó) teve filho CENTRAL com underflow; rem = filho sobrevivente.
     * Tenta rotação à esquerda, depois à direita, depois fusão com esquerdo.
     */
    private Node fix3Mid(Node x, Node rem) {
        Node sibL = x.left, sibR = x.right;
        if (sibL.isThreeNode()) {
            // Rotação: toma emprestado do irmão esquerdo
            Node newMid = new Node(x.key1, x.val1);
            newMid.left = sibL.right;
            newMid.mid  = rem;
            x.key1 = sibL.key2; x.val1 = sibL.val2;
            sibL.numKeys = 1; sibL.key2 = null; sibL.val2 = null; sibL.right = null;
            x.mid = newMid;
        } else if (sibR.isThreeNode()) {
            // Rotação: toma emprestado do irmão direito
            Node newMid = new Node(x.key2, x.val2);
            newMid.left = rem;
            newMid.mid  = sibR.left;
            x.key2 = sibR.key1; x.val2 = sibR.val1;
            sibR.key1 = sibR.key2; sibR.val1 = sibR.val2;
            sibR.numKeys = 1; sibR.key2 = null; sibR.val2 = null;
            sibR.left = sibR.mid; sibR.mid = sibR.right; sibR.right = null;
            x.mid = newMid;
        } else {
            // Fusão com esquerdo: [sibL | x.key1 | rem] → 3-nó; x perde key1, vira 2-nó
            Node merged   = new Node(sibL.key1, sibL.val1);
            merged.key2   = x.key1; merged.val2 = x.val1;
            merged.numKeys = 2;
            merged.left   = sibL.left;
            merged.mid    = sibL.mid;
            merged.right  = rem;
            x.key1 = x.key2; x.val1 = x.val2;
            x.numKeys = 1; x.key2 = null; x.val2 = null;
            x.left = merged; x.mid = x.right; x.right = null;
        }
        underflow = false;
        return x;
    }

    /**
     * Pai x (3-nó) teve filho DIREITO com underflow; rem = filho sobrevivente.
     * Irmão preferencial = x.mid.
     */
    private Node fix3Right(Node x, Node rem) {
        Node sib = x.mid;
        if (sib.isThreeNode()) {
            // Rotação via irmão central
            Node newRight = new Node(x.key2, x.val2);
            newRight.left = sib.right;
            newRight.mid  = rem;
            x.key2 = sib.key2; x.val2 = sib.val2;
            sib.numKeys = 1; sib.key2 = null; sib.val2 = null; sib.right = null;
            x.right = newRight;
        } else {
            // Fusão: [sib | x.key2 | rem] → 3-nó; x perde key2, vira 2-nó
            Node merged   = new Node(sib.key1, sib.val1);
            merged.key2   = x.key2; merged.val2 = x.val2;
            merged.numKeys = 2;
            merged.left   = sib.left;
            merged.mid    = sib.mid;
            merged.right  = rem;
            x.numKeys = 1; x.key2 = null; x.val2 = null;
            x.mid = merged; x.right = null;
        }
        underflow = false;
        return x;
    }

    // =========================================================================
    // Utilitários
    // =========================================================================

    @Override public boolean isEmpty() { return root == null; }
    @Override public int     size()    { return size; }

    // =========================================================================
    // Impressão visual da árvore (útil para os testes da Fase 5)
    // =========================================================================

    public void printTree() {
        System.out.println("=== Árvore 2-3 ===");
        printTree(root, "", true);
        System.out.println("==================");
    }

    private void printTree(Node x, String indent, boolean last) {
        if (x == null) return;
        System.out.print(indent + (last ? "└── " : "├── "));
        System.out.println(x.isTwoNode()
            ? "[" + x.key1 + "]"
            : "[" + x.key1 + " | " + x.key2 + "]");

        if (!x.isLeaf()) {
            String next = indent + (last ? "    " : "│   ");
            if (x.isTwoNode()) {
                printTree(x.left, next, false);
                printTree(x.mid,  next, true);
            } else {
                printTree(x.left,  next, false);
                printTree(x.mid,   next, false);
                printTree(x.right, next, true);
            }
        }
    }
}
