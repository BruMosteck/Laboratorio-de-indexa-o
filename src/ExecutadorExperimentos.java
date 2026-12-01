// nome: bruno simcka mosteck
// ra: 43748
// email: bruno_43748@aluno.eseg.edu.br

public class ExecutadorExperimentos {
    public static void exp1BuscaExata() {
        System.out.println("\n1: Busca exata");
        executarBusca(10000);
    }

    private static void executarBusca(int qtd) {
        Registro[] dados = GeradorDados.gerarAleatorio(qtd);
        //mantem a capacidade nos testes de crescimento
        TabelaHash hash = new TabelaHash(15000);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        for (Registro r : dados) {
            hash.inserir(r);
            bst.inserir(r);
            avl.inserir(r);
        }

        //guarda as colisoes da montagem antes de zerar
        long colisoes = hash.getColisoes();
        hash.resetarMetricas();
        bst.resetarMetricas();
        avl.resetarMetricas();
        long maxHash = 0, maxBST = 0, maxAVL = 0;
        int encontradosHash = 0, encontradosBST = 0, encontradosAVL = 0;

        for (int i = 0; i < 1000; i++) {
            //800 ids do vetor e 200 acima do maior id
            int buscaId = (i < 800) ? dados[i].getId() : qtd + 1 + (i - 800);
            boolean existe = i < 800;
            long inspAnt = hash.getInspecoes();
            Registro rHash = hash.buscar(buscaId);
            maxHash = Math.max(maxHash, hash.getInspecoes() - inspAnt);

            inspAnt = bst.getInspecoes();
            Registro rBST = bst.buscar(buscaId);
            maxBST = Math.max(maxBST, bst.getInspecoes() - inspAnt);

            inspAnt = avl.getInspecoes();
            Registro rAVL = avl.buscar(buscaId);
            maxAVL = Math.max(maxAVL, avl.getInspecoes() - inspAnt);

            if (rHash != null) encontradosHash++;
            if (rBST != null) encontradosBST++;
            if (rAVL != null) encontradosAVL++;
            if ((rHash != null) != existe || (rBST != null) != existe || (rAVL != null) != existe)
                throw new IllegalStateException("Busca com resultado errado no id " + buscaId);
        }

        System.out.println("Registros: " + qtd + " | buscas: 1000 (800 existentes e 200 inexistentes)");
        System.out.println("Chaves: ids das posicoes 0 a 799 de gerarAleatorio(" + qtd + "), depois " + (qtd + 1) + " a " + (qtd + 200));
        System.out.println("Hash -> media: " + hash.getInspecoes()/1000.0 + " | max: " + maxHash + " | encontrados: " + encontradosHash);
        System.out.println("        capacidade: " + hash.getCapacidade() + " | carga: " + hash.getFatorCarga() + " | colisoes na montagem: " + colisoes);
        System.out.println("BST  -> media: " + bst.getInspecoes()/1000.0 + " | max: " + maxBST + " | altura: " + bst.getAltura() + " | encontrados: " + encontradosBST);
        System.out.println("AVL  -> media: " + avl.getInspecoes()/1000.0 + " | max: " + maxAVL + " | altura: " + avl.getAltura() + " | encontrados: " + encontradosAVL);
    }

    public static void exp2EfeitoOrdem() {
        System.out.println("\n2: Efeito da ordem (1000 registros)");
        executarOrdem("Aleatoria", GeradorDados.gerarAleatorio(1000));
        executarOrdem("Crescente", GeradorDados.gerarCrescente(1000));
        executarOrdem("Decrescente", GeradorDados.gerarDecrescente(1000));
    }

    private static void executarOrdem(String ordem, Registro[] dados) {
        //cada ordem comeca com arvores vazias
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        bst.resetarMetricas();
        avl.resetarMetricas();
        for (Registro r : dados) {
            bst.inserir(r);
            avl.inserir(r);
        }
        System.out.println("Ordem " + ordem + ":");
        System.out.println("BST -> altura: " + bst.getAltura() + " | inspecoes: " + bst.getInspecoes());
        System.out.println("AVL -> altura: " + avl.getAltura() + " | inspecoes: " + avl.getInspecoes() + " | rotacoes: " + avl.getRotacoes());
    }

    public static void exp3Intervalo() {
        System.out.println("\n3: Intervalo de 4000 a 6000, inclusive");
        Registro[] dados = GeradorDados.gerarAleatorio(10000);
        TabelaHash hash = new TabelaHash(15000);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        for (Registro r : dados) {
            hash.inserir(r);
            bst.inserir(r);
            avl.inserir(r);
        }
        hash.resetarMetricas();
        bst.resetarMetricas();
        avl.resetarMetricas();
        ListaResultados rHash = hash.consultarIntervalo(4000, 6000);
        ListaResultados rBST = bst.consultarIntervalo(4000, 6000);
        ListaResultados rAVL = avl.consultarIntervalo(4000, 6000);
        if (rHash.getQuantidade() != 2001 || rBST.getQuantidade() != 2001 || rAVL.getQuantidade() != 2001)
            throw new IllegalStateException("O intervalo precisa encontrar 2001 registros.");

        System.out.println("Hash -> encontrados: " + rHash.getQuantidade() + " | inspecoes: " + hash.getInspecoes());
        System.out.println("BST  -> encontrados: " + rBST.getQuantidade() + " | inspecoes: " + bst.getInspecoes());
        System.out.println("AVL  -> encontrados: " + rAVL.getQuantidade() + " | inspecoes: " + avl.getInspecoes());
        System.out.println("Hash: varre os buckets e as cadeias. Nao garante ordem por id.");
        System.out.println("Neste conjunto a saida da Hash fica crescente por coincidencia dos ids com os buckets.");
        System.out.println("BST e AVL: podam os lados fora da faixa e devolvem em ordem crescente.");
        System.out.println("Os resultados completos podem ser exibidos na consulta manual.");
    }

    public static void exp4Crescimento() {
        System.out.println("\n4: Crescimento da entrada");
        executarBusca(1000);
        executarBusca(5000);
        executarBusca(10000);
    }

    public static void executarTodos() {
        exp1BuscaExata();
        exp2EfeitoOrdem();
        exp3Intervalo();
        exp4Crescimento();
    }
}
