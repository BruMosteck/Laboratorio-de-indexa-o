// nome: bruno simcka mosteck
// ra: 43748
// email: bruno_43748@aluno.eseg.edu.br

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        //da pra rodar os testes oficiais direto pelo terminal tmb
        if (args.length > 0 && args[0].equals("experimentos")) {
            ExecutadorExperimentos.executarTodos();
            return;
        }

        Scanner sc = new Scanner(System.in);
        TabelaHash hash = new TabelaHash(15000);
        ArvoreBST bst = new ArvoreBST();
        ArvoreAVL avl = new ArvoreAVL();
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\nLaboratorio de indexacao");
            System.out.println("1. Experimento de busca exata");
            System.out.println("2. Experimento de ordem de insercao");
            System.out.println("3. Experimento de intervalo");
            System.out.println("4. Experimento de crescimento");
            System.out.println("5. Executar todos os experimentos");
            System.out.println("6. Gerar dados para as operacoes manuais");
            System.out.println("7. Inserir ou atualizar um registro");
            System.out.println("8. Buscar por id");
            System.out.println("9. Remover por id");
            System.out.println("10. Exibir BST e AVL em ordem");
            System.out.println("11. Consultar intervalo");
            System.out.println("12. Exibir metricas");
            System.out.println("13. Zerar metricas manuais");
            System.out.println("0. Sair");
            opcao = lerInt(sc, "Escolha: ");

            switch (opcao) {
                case 1: ExecutadorExperimentos.exp1BuscaExata(); break;
                case 2: ExecutadorExperimentos.exp2EfeitoOrdem(); break;
                case 3: ExecutadorExperimentos.exp3Intervalo(); break;
                case 4: ExecutadorExperimentos.exp4Crescimento(); break;
                case 5: ExecutadorExperimentos.executarTodos(); break;
                case 6:
                    int qtd = lerInt(sc, "Quantidade de registros: ");
                    int ordem = lerInt(sc, "Ordem (1 aleatoria, 2 crescente, 3 decrescente): ");
                    if (qtd < 0 || ordem < 1 || ordem > 3) {
                        System.out.println("Quantidade ou ordem invalida.");
                        break;
                    }
                    Registro[] dados;
                    if (ordem == 1) dados = GeradorDados.gerarAleatorio(qtd);
                    else if (ordem == 2) dados = GeradorDados.gerarCrescente(qtd);
                    else dados = GeradorDados.gerarDecrescente(qtd);
                    //troca as 3 juntas pra manter os mesmos reg
                    hash = new TabelaHash(15000);
                    bst = new ArvoreBST();
                    avl = new ArvoreAVL();
                    for (Registro r : dados) {
                        hash.inserir(r);
                        bst.inserir(r);
                        avl.inserir(r);
                    }
                    System.out.println("Dados anteriores substituidos. Registros: " + hash.getTamanho());
                    break;
                case 7:
                    int id = lerInt(sc, "Id: ");
                    System.out.print("Nome: ");
                    String nome = sc.hasNextLine() ? sc.nextLine() : "";
                    System.out.print("Categoria: ");
                    String categoria = sc.hasNextLine() ? sc.nextLine() : "";
                    int pontuacao = lerInt(sc, "Pontuacao: ");
                    Registro registro = new Registro(id, nome, categoria, pontuacao);
                    hash.inserir(registro);
                    bst.inserir(registro);
                    avl.inserir(registro);
                    System.out.println("Registro inserido ou atualizado nas 3 estruturas.");
                    break;
                case 8:
                    int buscaId = lerInt(sc, "Id: ");
                    System.out.println("Hash: " + hash.buscar(buscaId));
                    System.out.println("BST: " + bst.buscar(buscaId));
                    System.out.println("AVL: " + avl.buscar(buscaId));
                    break;
                case 9:
                    int removerId = lerInt(sc, "Id: ");
                    System.out.println("Removido na Hash: " + hash.remover(removerId));
                    System.out.println("Removido na BST: " + bst.remover(removerId));
                    System.out.println("Removido na AVL: " + avl.remover(removerId));
                    break;
                case 10:
                    System.out.println("BST:");
                    bst.exibirEmOrdem();
                    System.out.println("AVL:");
                    avl.exibirEmOrdem();
                    break;
                case 11:
                    int min = lerInt(sc, "Id minimo: ");
                    int max = lerInt(sc, "Id maximo: ");
                    if (min > max) {
                        System.out.println("O minimo precisa ser menor ou igual ao maximo.");
                        break;
                    }
                    System.out.println("Hash (ordem dos buckets):");
                    hash.consultarIntervalo(min, max).exibir();
                    System.out.println("BST (ordem crescente):");
                    bst.consultarIntervalo(min, max).exibir();
                    System.out.println("AVL (ordem crescente):");
                    avl.consultarIntervalo(min, max).exibir();
                    break;
                case 12:
                    System.out.println("Hash -> registros: " + hash.getTamanho() + " | capacidade: " + hash.getCapacidade() + " | carga: " + hash.getFatorCarga());
                    System.out.println("        inspecoes: " + hash.getInspecoes() + " | colisoes: " + hash.getColisoes());
                    System.out.println("BST -> altura: " + bst.getAltura() + " | inspecoes: " + bst.getInspecoes());
                    System.out.println("AVL -> altura: " + avl.getAltura() + " | inspecoes: " + avl.getInspecoes() + " | rotacoes: " + avl.getRotacoes());
                    System.out.println("Metricas acumuladas desde a criacao ou o ultimo reset.");
                    break;
                case 13:
                    hash.resetarMetricas();
                    bst.resetarMetricas();
                    avl.resetarMetricas();
                    System.out.println("Metricas zeradas. Os registros continuam nas estruturas.");
                    break;
                case 0: System.out.println("Encerrando..."); break;
                default: System.out.println("Opcao invalida.");
            }
        }
        sc.close();
    }

    private static int lerInt(Scanner sc, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!sc.hasNextLine()) return 0;
            String texto = sc.nextLine();
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero inteiro valido.");
            }
        }
    }
}
