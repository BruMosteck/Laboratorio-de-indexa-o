// nome: bruno simcka mosteck
// ra: 43748
// email: bruno_43748@aluno.eseg.edu.br

class NoAVL {
    Registro registro;
    NoAVL esquerdo, direito;
    int altura;

    public NoAVL(Registro registro) {
        this.registro = registro;
        this.esquerdo = null;
        this.direito = null;
        this.altura = 0;
    }
}

public class ArvoreAVL {
    private NoAVL raiz;
    private boolean removido;
    private long inspecoes;
    private long rotacoes;

    public ArvoreAVL() {
        this.raiz = null;
        this.inspecoes = 0;
    }

    private int altura(NoAVL no) {
        return no == null ? -1 : no.altura;
    }

    private int fatorBalanceamento(NoAVL no) {
        return no == null ? 0 : altura(no.esquerdo) - altura(no.direito);
    }

    private void atualizarAltura(NoAVL no) {
        if (no != null) {
            no.altura = 1 + Math.max(altura(no.esquerdo), altura(no.direito));
        }
    }

    private NoAVL rotacaoDireita(NoAVL y) {
        rotacoes++;
        NoAVL x = y.esquerdo;
        NoAVL T2 = x.direito;

        x.direito = y;
        y.esquerdo = T2;

        atualizarAltura(y);
        atualizarAltura(x);

        return x;
    }

    private NoAVL rotacaoEsquerda(NoAVL x) {
        rotacoes++;
        NoAVL y = x.direito;
        NoAVL T2 = y.esquerdo;

        y.esquerdo = x;
        x.direito = T2;

        atualizarAltura(x);
        atualizarAltura(y);

        return y;
    }

    public void inserir(Registro registro) {
        if (registro == null) return;
        raiz = inserirRecursivo(raiz, registro);
    }

    private NoAVL inserirRecursivo(NoAVL no, Registro registro) {
        if (no == null) return new NoAVL(registro);

        inspecoes++;
        if (registro.getId() < no.registro.getId()) {
            no.esquerdo = inserirRecursivo(no.esquerdo, registro);
        } else if (registro.getId() > no.registro.getId()) {
            no.direito = inserirRecursivo(no.direito, registro);
        } else {
            no.registro = registro; //aqui faz o update
            return no;
        }

        atualizarAltura(no);
        int fb = fatorBalanceamento(no);

        //aqui sao as rotacoes
        if (fb > 1 && registro.getId() < no.esquerdo.registro.getId())
            return rotacaoDireita(no);
        if (fb < -1 && registro.getId() > no.direito.registro.getId())
            return rotacaoEsquerda(no);
        if (fb > 1 && registro.getId() > no.esquerdo.registro.getId()) {
            no.esquerdo = rotacaoEsquerda(no.esquerdo);
            return rotacaoDireita(no);
        }
        if (fb < -1 && registro.getId() < no.direito.registro.getId()) {
            no.direito = rotacaoDireita(no.direito);
            return rotacaoEsquerda(no);
        }
        return no;
    }

    public Registro buscar(int id) {
        return buscarRecursivo(raiz, id);
    }

    private Registro buscarRecursivo(NoAVL no, int id) {
        if (no == null) return null;

        inspecoes++;
        if (id == no.registro.getId()) return no.registro;
        if (id < no.registro.getId()) return buscarRecursivo(no.esquerdo, id);
        return buscarRecursivo(no.direito, id);
    }

    public boolean remover(int id) {
        removido = false;
        raiz = removerRecursivo(raiz, id);
        return removido;
    }

    private NoAVL removerRecursivo(NoAVL no, int id) {
        if (no == null) return null;
        inspecoes++;

        if (id < no.registro.getId()) {
            no.esquerdo = removerRecursivo(no.esquerdo, id);
        } else if (id > no.registro.getId()) {
            no.direito = removerRecursivo(no.direito, id);
        } else {
            removido = true;
            //com 0 ou 1 filho ja devolve o que sobrou
            if (no.esquerdo == null) return no.direito;
            if (no.direito == null) return no.esquerdo;

            //com 2 filhos usa o menor da direita
            NoAVL sucessor = encontrarMinimo(no.direito);
            no.registro = sucessor.registro;
            no.direito = removerRecursivo(no.direito, sucessor.registro.getId());
        }

        atualizarAltura(no);
        int fb = fatorBalanceamento(no);
        //na remocao olha o balanceamento do filho tmb
        if (fb > 1) {
            if (fatorBalanceamento(no.esquerdo) < 0)
                no.esquerdo = rotacaoEsquerda(no.esquerdo);
            return rotacaoDireita(no);
        }
        if (fb < -1) {
            if (fatorBalanceamento(no.direito) > 0)
                no.direito = rotacaoDireita(no.direito);
            return rotacaoEsquerda(no);
        }
        return no;
    }

    private NoAVL encontrarMinimo(NoAVL no) {
        inspecoes++;
        while (no.esquerdo != null) {
            no = no.esquerdo;
            inspecoes++;
        }
        return no;
    }

    public void exibirEmOrdem() {
        exibirEmOrdemRecursivo(raiz);
        System.out.println();
    }

    private void exibirEmOrdemRecursivo(NoAVL no) {
        if (no != null) {
            exibirEmOrdemRecursivo(no.esquerdo);
            System.out.print(no.registro.getId() + " ");
            exibirEmOrdemRecursivo(no.direito);
        }
    }

    public ListaResultados consultarIntervalo(int min, int max) {
        ListaResultados resultado = new ListaResultados();
        if (min <= max) consultarIntervaloRecursivo(raiz, min, max, resultado);
        return resultado;
    }

    private void consultarIntervaloRecursivo(NoAVL no, int min, int max, ListaResultados resultado) {
        if (no == null) return;
        inspecoes++;
        //so passa nos lados que podem ter reg do intervalo
        if (min < no.registro.getId())
            consultarIntervaloRecursivo(no.esquerdo, min, max, resultado);
        if (no.registro.getId() >= min && no.registro.getId() <= max)
            resultado.add(no.registro);
        if (max > no.registro.getId())
            consultarIntervaloRecursivo(no.direito, min, max, resultado);
    }

    public int getAltura() { return altura(raiz); }

    public void resetarMetricas() {
        this.inspecoes = 0;
        this.rotacoes = 0;
    }

    public long getInspecoes() { return inspecoes; }
    public long getRotacoes() { return rotacoes; }
}
