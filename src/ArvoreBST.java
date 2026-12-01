// nome: bruno simcka mosteck
// ra: 43748
// email: bruno_43748@aluno.eseg.edu.br

class NoBST {
    Registro registro;
    NoBST esquerdo, direito;

    public NoBST(Registro registro) {
        this.registro = registro;
        this.esquerdo = null;
        this.direito = null;
    }
}

public class ArvoreBST {
    private NoBST raiz;
    private boolean removido;
    private long inspecoes; //aqui sao os nos visitados

    public ArvoreBST() {
        this.raiz = null;
        this.inspecoes = 0;
    }

    public void inserir(Registro registro) {
        if (registro == null) return;
        raiz = inserirRecursivo(raiz, registro);
    }

    private NoBST inserirRecursivo(NoBST no, Registro registro) {
        if (no == null) return new NoBST(registro);

        inspecoes++;
        if (registro.getId() < no.registro.getId()) {
            no.esquerdo = inserirRecursivo(no.esquerdo, registro);
        } else if (registro.getId() > no.registro.getId()) {
            no.direito = inserirRecursivo(no.direito, registro);
        } else {
            no.registro = registro; //aqui ocorre o update do id se estiver duplicado
        }
        return no;
    }

    public Registro buscar(int id) {
        return buscarRecursivo(raiz, id);
    }

    private Registro buscarRecursivo(NoBST no, int id) {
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

    private NoBST removerRecursivo(NoBST no, int id) {
        if (no == null) return null;

        inspecoes++;
        if (id < no.registro.getId()) {
            no.esquerdo = removerRecursivo(no.esquerdo, id);
        } else if (id > no.registro.getId()) {
            no.direito = removerRecursivo(no.direito, id);
        } else {
            removido = true;
            //com 0 ou 1 filho devolve o que sobrou
            if (no.esquerdo == null) return no.direito;
            if (no.direito == null) return no.esquerdo;

            //com 2 filhos usa o menor da direita
            NoBST sucessor = encontrarMinimo(no.direito);
            no.registro = sucessor.registro;
            no.direito = removerRecursivo(no.direito, sucessor.registro.getId());
        }
        return no;
    }

    private NoBST encontrarMinimo(NoBST no) {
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

    private void exibirEmOrdemRecursivo(NoBST no) {
        if (no != null) {
            exibirEmOrdemRecursivo(no.esquerdo);
            System.out.print(no.registro.getId() + " ");
            exibirEmOrdemRecursivo(no.direito);
        }
    }

    public int getAltura() {
        return calcularAltura(raiz);
    }

    private int calcularAltura(NoBST no) {
        if (no == null) return -1;
        return 1 + Math.max(calcularAltura(no.esquerdo), calcularAltura(no.direito));
    }

    //consulta por intervalo
    public ListaResultados consultarIntervalo(int min, int max) {
        ListaResultados resultado = new ListaResultados();
        if (min <= max) consultarIntervaloRecursivo(raiz, min, max, resultado);
        return resultado;
    }

    private void consultarIntervaloRecursivo(NoBST no, int min, int max, ListaResultados resultado) {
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

    public void resetarMetricas() {
        this.inspecoes = 0;
    }

    public long getInspecoes() { return inspecoes; }
}
