// nome: bruno simcka mosteck
// ra: 43748
// email: bruno_43748@aluno.eseg.edu.br

class NoHash {
    Registro registro;
    NoHash proximo;

    public NoHash(Registro registro) {
        this.registro = registro;
        this.proximo = null;
    }
}

public class TabelaHash {
    private NoHash[] tabela;
    private int capacidade;
    private int tamanho;

    //metricas
    private long colisoes;
    private long inspecoes;

    public TabelaHash(int capacidade) {
        if (capacidade <= 0)
            throw new IllegalArgumentException("Capacidade precisa ser maior que 0.");
        this.capacidade = capacidade;
        this.tabela = new NoHash[capacidade];
        this.tamanho = 0;
        this.inspecoes = 0;
    }

    private int hash(int id) {
        return Math.floorMod(id, capacidade);
    }

    public void inserir(Registro registro) {
        if (registro == null) return;
        int indice = hash(registro.getId());
        NoHash atual = tabela[indice];

        if (atual == null) {
            tabela[indice] = new NoHash(registro);
            tamanho++;
            return;
        }

        while (atual != null) {
            inspecoes++;
            if (atual.registro.getId() == registro.getId()) {
                //atualiza o reg se o id ja existir
                atual.registro = registro;
                return;
            }
            if (atual.proximo == null) break;
            atual = atual.proximo;
        }
        colisoes++; //novo id em um bucket ja ocupado
        atual.proximo = new NoHash(registro);
        tamanho++;
    }

    public Registro buscar(int id) {
        int indice = hash(id);
        NoHash atual = tabela[indice];

        while (atual != null) {
            inspecoes++;
            if (atual.registro.getId() == id) {
                return atual.registro;
            }
            atual = atual.proximo;
        }
        return null;
    }

    public boolean remover(int id) {
        int indice = hash(id);
        NoHash atual = tabela[indice];
        NoHash anterior = null;

        while (atual != null) {
            inspecoes++;
            if (atual.registro.getId() == id) {
                if (anterior == null) {
                    tabela[indice] = atual.proximo;
                } else {
                    anterior.proximo = atual.proximo;
                }
                tamanho--;
                return true;
            }
            anterior = atual;
            atual = atual.proximo;
        }
        return false;
    }

    //a hash precisa olhar td, nao usa a ordem dos ids
    public ListaResultados consultarIntervalo(int min, int max) {
        ListaResultados resultado = new ListaResultados();
        if (min > max) return resultado;
        for (int i = 0; i < capacidade; i++) {
            NoHash atual = tabela[i];
            while (atual != null) {
                inspecoes++;
                int id = atual.registro.getId();
                if (id >= min && id <= max) resultado.add(atual.registro);
                atual = atual.proximo;
            }
        }
        return resultado;
    }

    public void resetarMetricas() {
        this.colisoes = 0;
        this.inspecoes = 0;
    }

    public int getCapacidade() { return capacidade; }
    public long getColisoes() { return colisoes; }
    public long getInspecoes() { return inspecoes; }
    public double getFatorCarga() { return (double) tamanho / capacidade; }
    public int getTamanho() { return tamanho; }
}
