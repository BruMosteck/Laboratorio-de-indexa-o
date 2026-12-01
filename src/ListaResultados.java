// nome: bruno simcka mosteck
// ra: 43748
// email: bruno_43748@aluno.eseg.edu.br

class NoResultado {
    Registro registro;
    NoResultado proximo;

    public NoResultado(Registro registro) {
        this.registro = registro;
    }
}

public class ListaResultados {
    private NoResultado inicio, fim;
    private int quantidade;

    public void add(Registro registro) {
        NoResultado novo = new NoResultado(registro);
        if (inicio == null) inicio = novo;
        else fim.proximo = novo;
        fim = novo;
        quantidade++;
    }

    public int getQuantidade() { return quantidade; }

    public Registro[] getRegistros() {
        Registro[] dados = new Registro[quantidade];
        NoResultado atual = inicio;
        for (int i = 0; i < quantidade; i++) {
            dados[i] = atual.registro;
            atual = atual.proximo;
        }
        return dados;
    }

    public void exibir() {
        NoResultado atual = inicio;
        while (atual != null) {
            System.out.println(atual.registro);
            atual = atual.proximo;
        }
        if (quantidade == 0) System.out.println("Nenhum registro encontrado.");
        System.out.println("Quantidade: " + quantidade);
    }
}
