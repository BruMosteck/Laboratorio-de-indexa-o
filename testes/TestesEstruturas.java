import java.util.Random;
import java.lang.reflect.Field;

public class TestesEstruturas {
    private static int verificacoes;

    public static void main(String[] args) throws Exception {
        testarVazias();
        testarColisoes();
        testarRotacoes();
        testarRemocoes();
        testarOperacoesAleatorias();
        testarIntervaloOficial();
        System.out.println("OK: " + verificacoes + " verificacoes.");
    }

    private static Registro registro(int id, int pontuacao) {
        return new Registro(id, "Sensor teste", "Teste", pontuacao);
    }

    private static void conferir(boolean condicao, String mensagem) {
        verificacoes++;
        if (!condicao) throw new AssertionError(mensagem);
    }

    private static void testarVazias() {
        TabelaHash hash = new TabelaHash(3);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        conferir(hash.buscar(1) == null && bst.buscar(1) == null && avl.buscar(1) == null, "busca vazia");
        conferir(!hash.remover(1) && !bst.remover(1) && !avl.remover(1), "remocao vazia");
        conferir(bst.getAltura() == -1 && avl.getAltura() == -1, "altura vazia");
        conferir(hash.consultarIntervalo(1, 2).getQuantidade() == 0, "intervalo hash vazio");
        conferir(bst.consultarIntervalo(1, 2).getQuantidade() == 0, "intervalo bst vazio");
        conferir(avl.consultarIntervalo(1, 2).getQuantidade() == 0, "intervalo avl vazio");
        for (int capacidade : new int[]{0, -1}) {
            boolean rejeitou = false;
            try { new TabelaHash(capacidade); }
            catch (IllegalArgumentException e) { rejeitou = true; }
            conferir(rejeitou, "capacidade invalida");
        }
    }

    private static void testarColisoes() {
        TabelaHash hash = new TabelaHash(3);
        for (int id : new int[]{6, 1, 4, 7, Integer.MIN_VALUE}) hash.inserir(registro(id, 10));
        conferir(hash.getTamanho() == 5, "tamanho hash");
        conferir(hash.getColisoes() == 3, "contagem de colisoes");
        hash.inserir(registro(4, 99));
        conferir(hash.getTamanho() == 5 && hash.getColisoes() == 3, "update nao cria colisao nova");
        conferir(hash.buscar(4).getPontuacao() == 99, "update na cadeia");
        conferir(hash.buscar(Integer.MIN_VALUE) != null, "menor inteiro");
        Registro[] resultado = hash.consultarIntervalo(0, 10).getRegistros();
        conferir(resultado[0].getId() == 6 && resultado[1].getId() == 1, "hash sem ordenacao artificial");
        hash.resetarMetricas();
        conferir(hash.buscar(7) != null && hash.getInspecoes() == 3, "inspecoes na cadeia");
        conferir(hash.remover(4) && hash.buscar(7) != null, "remocao no meio");
        conferir(hash.remover(1) && hash.remover(7), "remocao inicio e fim");
        conferir(!hash.remover(7), "remocao repetida");
        conferir(hash.getTamanho() == 2, "tamanho depois de remover");
        conferir(hash.getCapacidade() == 3 && hash.getFatorCarga() == 2.0/3, "capacidade e carga");
    }

    private static void testarRotacoes() throws Exception {
        int[][] casos = {{3,2,1}, {1,2,3}, {3,1,2}, {1,3,2}};
        for (int i = 0; i < casos.length; i++) {
            ArvoreAVL avl = new ArvoreAVL();
            for (int id : casos[i]) avl.inserir(registro(id, 0));
            conferir(avl.getRotacoes() == (i < 2 ? 1 : 2), "rotacoes simples e duplas");
            conferir(avl.getAltura() == 1, "altura depois da rotacao");
            validarAVL(avl);
        }
        //na remocao o filho tmb pode ter fb zero
        ArvoreAVL avl = new ArvoreAVL();
        for (int id : new int[]{4,2,5,1,3}) avl.inserir(registro(id, 0));
        avl.resetarMetricas();
        conferir(avl.remover(5), "remocao com rebalanceamento");
        conferir(avl.getRotacoes() == 1, "rotacao com fb zero no filho");
        validarAVL(avl);
    }

    private static void testarRemocoes() throws Exception {
        //raiz sozinha, com 1 filho e com 2 filhos
        for (int[] ids : new int[][]{{2}, {2,1}, {2,3}, {4,2,6,1,3,5,7}}) {
            ArvoreBST bst = new ArvoreBST();
            ArvoreAVL avl = new ArvoreAVL();
            for (int id : ids) {
                bst.inserir(registro(id, 0));
                avl.inserir(registro(id, 0));
            }
            conferir(bst.remover(ids[0]) && avl.remover(ids[0]), "remover raiz");
            conferir(bst.buscar(ids[0]) == null && avl.buscar(ids[0]) == null, "raiz saiu");
            conferir(!bst.remover(999) && !avl.remover(999), "id ausente");
            for (int i = 1; i < ids.length; i++)
                conferir(bst.buscar(ids[i]) != null && avl.buscar(ids[i]) != null, "filhos preservados");
            validarAVL(avl);
        }
    }

    private static void testarOperacoesAleatorias() throws Exception {
        TabelaHash hash = new TabelaHash(17);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        Registro[] esperado = new Registro[301];
        Random random = new Random(43748);
        for (int passo = 0; passo < 3000; passo++) {
            int indice = random.nextInt(esperado.length);
            int id = indice - 150;
            if (random.nextBoolean()) {
                Registro r = registro(id, passo);
                esperado[indice] = r;
                hash.inserir(r);
                bst.inserir(r);
                avl.inserir(r);
            } else {
                boolean existe = esperado[indice] != null;
                conferir(hash.remover(id) == existe, "remocao hash aleatoria");
                conferir(bst.remover(id) == existe, "remocao bst aleatoria");
                conferir(avl.remover(id) == existe, "remocao avl aleatoria");
                esperado[indice] = null;
            }
            validarAVL(avl);
            if (passo % 25 == 0) {
                int qtd = 0;
                for (int i = 0; i < esperado.length; i++) {
                    conferir(hash.buscar(i-150) == esperado[i], "busca hash aleatoria");
                    conferir(bst.buscar(i-150) == esperado[i], "busca bst aleatoria");
                    conferir(avl.buscar(i-150) == esperado[i], "busca avl aleatoria");
                    if (esperado[i] != null) qtd++;
                }
                conferir(hash.getTamanho() == qtd, "tamanho aleatorio");
                conferirIntervalo(hash.consultarIntervalo(-40, 60), esperado, false);
                conferirIntervalo(bst.consultarIntervalo(-40, 60), esperado, true);
                conferirIntervalo(avl.consultarIntervalo(-40, 60), esperado, true);
            }
        }
        for (int i = 0; i < esperado.length; i++) {
            boolean existe = esperado[i] != null;
            conferir(hash.remover(i-150) == existe, "esvaziar hash");
            conferir(bst.remover(i-150) == existe, "esvaziar bst");
            conferir(avl.remover(i-150) == existe, "esvaziar avl");
            validarAVL(avl);
        }
        conferir(hash.getTamanho() == 0 && bst.getAltura() == -1 && avl.getAltura() == -1, "estruturas esvaziadas");
    }

    private static void conferirIntervalo(ListaResultados lista, Registro[] esperado, boolean ordenado) {
        boolean[] vistos = new boolean[301];
        int qtd = 0;
        for (int id = -40; id <= 60; id++) if (esperado[id+150] != null) qtd++;
        conferir(lista.getQuantidade() == qtd, "quantidade no intervalo");
        int anterior = Integer.MIN_VALUE;
        for (Registro r : lista.getRegistros()) {
            int id = r.getId();
            conferir(id >= -40 && id <= 60, "limites do intervalo");
            conferir(r == esperado[id+150] && !vistos[id+150], "resultado correto sem duplicar");
            if (ordenado) conferir(id > anterior, "intervalo em ordem");
            vistos[id+150] = true;
            anterior = id;
        }
    }

    private static void testarIntervaloOficial() throws Exception {
        TabelaHash hash = new TabelaHash(15000);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        for (Registro r : GeradorDados.gerarAleatorio(10000)) {
            hash.inserir(r);
            bst.inserir(r);
            avl.inserir(r);
        }
        for (ListaResultados lista : new ListaResultados[]{hash.consultarIntervalo(4000,6000), bst.consultarIntervalo(4000,6000), avl.consultarIntervalo(4000,6000)}) {
            conferir(lista.getQuantidade() == 2001, "intervalo oficial");
            boolean[] vistos = new boolean[2001];
            for (Registro r : lista.getRegistros()) {
                conferir(r.getId() >= 4000 && r.getId() <= 6000, "limites oficiais");
                conferir(!vistos[r.getId()-4000], "sem repetidos no intervalo oficial");
                vistos[r.getId()-4000] = true;
            }
        }
        conferir(bst.consultarIntervalo(20000,30000).getQuantidade() == 0, "intervalo sem resultado bst");
        conferir(avl.consultarIntervalo(20000,30000).getQuantidade() == 0, "intervalo sem resultado avl");
        conferir(hash.consultarIntervalo(20000,30000).getQuantidade() == 0, "intervalo sem resultado hash");
        conferir(hash.consultarIntervalo(9,1).getQuantidade() == 0, "intervalo invertido hash");
        conferir(bst.consultarIntervalo(9,1).getQuantidade() == 0, "intervalo invertido bst");
        conferir(avl.consultarIntervalo(9,1).getQuantidade() == 0, "intervalo invertido avl");
        validarAVL(avl);
    }

    private static void validarAVL(ArvoreAVL avl) throws Exception {
        //so o teste olha a raiz pra conferir os nos internos
        Field campo = ArvoreAVL.class.getDeclaredField("raiz");
        campo.setAccessible(true);
        conferir(validarNo((NoAVL)campo.get(avl), Long.MIN_VALUE, Long.MAX_VALUE) == avl.getAltura(), "altura da raiz");
    }

    private static int validarNo(NoAVL no, long min, long max) {
        if (no == null) return -1;
        int id = no.registro.getId();
        conferir(id > min && id < max, "ordem interna avl");
        int esquerda = validarNo(no.esquerdo, min, id);
        int direita = validarNo(no.direito, id, max);
        conferir(Math.abs(esquerda-direita) <= 1, "balanceamento avl");
        int altura = 1 + Math.max(esquerda, direita);
        conferir(no.altura == altura, "altura salva no no");
        return altura;
    }
}
