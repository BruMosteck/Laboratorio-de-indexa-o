# Laboratório de Indexação

Bruno Simcka Mosteck
Professor: Bruno de Abreu Iizuka Moritani

Laboratorio de indexacao com Tabela Hash, BST e AVL, usando os dados do professor.

## Obter o projeto

```bash
git clone https://github.com/BruMosteck/Laboratorio-de-indexa-o.git
cd Laboratorio-de-indexa-o
```

## Abrir no IntelliJ

Abra esta pasta como projeto, selecione um JDK 17 ou superior e execute `src/Main.java`.
Os arquivos Java usam UTF-8. Os experimentos e os testes foram verificados com JDK 21 e JDK 27.

## Compilar e executar pelo PowerShell

Dentro desta pasta:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

Para executar os quatro experimentos sem abrir o menu:

```powershell
java -cp out Main experimentos
```

Para executar os testes das estruturas:

```powershell
javac -encoding UTF-8 -d out src/*.java testes/*.java
java -cp out TestesEstruturas
```

## O que tem no programa

- Hash com encadeamento feito com nos proprios, capacidade 15.000 nos experimentos e funcao `Math.floorMod(id, capacidade)`.
- BST com insercao, busca, remocao, percurso em ordem, altura e intervalo.
- AVL com as mesmas operacoes, atualizacao das alturas e rotacoes depois de inserir e remover.
- Lista propria para guardar os resultados dos intervalos, sem ordenar artificialmente a Hash.
- Menu para os quatro experimentos e para operar manualmente nas tres estruturas.
- Mesma politica para ids repetidos: atualizar o registro, sem duplicar a chave.

As operacoes manuais comecam com estruturas vazias. A opcao 6 substitui os dados manuais nas tres estruturas ao mesmo tempo. Os experimentos usam estruturas separadas e nao alteram os dados manuais.

## Metricas

Cada no com chave examinada conta como uma inspecao. No caso de um bucket vazio, a Hash faz zero inspecoes de chaves; isso nao significa tempo de execucao zero. Nas arvores, altura vazia vale -1 e uma folha tem altura 0. Uma rotacao dupla conta como duas rotacoes.

Na Hash, uma colisao e contada quando um novo id entra em um bucket ja ocupado. Atualizar um id existente nao cria outra colisao. O reset zera os contadores e mantem os registros. O experimento guarda as colisoes da montagem antes de zerar as inspecoes das buscas.

A capacidade da Hash fica em 15.000 nos tres tamanhos do experimento 4. O fator de carga e a quantidade atual dividida pela capacidade. Nao ha redimensionamento automatico.

## Experimentos

1. Busca: 10.000 registros aleatorios e 1.000 buscas, sendo 800 existentes e 200 inexistentes.
2. Ordem: 1.000 registros nas ordens aleatoria, crescente e decrescente, reconstruindo as arvores em cada caso.
3. Intervalo: 10.000 registros e consulta inclusiva de 4.000 a 6.000, com 2.001 resultados.
4. Crescimento: repete a metodologia de busca com 1.000, 5.000 e 10.000 registros.

As 800 chaves existentes sao os ids das posicoes 0 a 799 do vetor aleatorio. As 200 inexistentes vao de `quantidade + 1` a `quantidade + 200`. A semente fixa do professor permite repetir exatamente as buscas.

## Relatório

- [Relatório revisado em Word](docs/Relatorio_ED2_Bruno.docx)
- [Ler o relatório no GitHub](RELATORIO.md)

As duas versões têm o mesmo conteúdo, com os resultados medidos e a análise dos experimentos.

## Arquivos

- `src/Registro.java` e `src/GeradorDados.java`: arquivos originais do professor.
- `src/TabelaHash.java`, `src/ArvoreBST.java` e `src/ArvoreAVL.java`: estruturas.
- `src/ListaResultados.java`: lista auxiliar dos intervalos.
- `src/ExecutadorExperimentos.java`: cargas e metricas oficiais.
- `src/Main.java`: menu.
- `src/TextosAuxiliares`: mantida sem alteracoes.
- `docs/Relatorio_ED2_Bruno.docx`: relatório técnico revisado.
- `testes/TestesEstruturas.java`: casos especiais, operacoes aleatorias e verificacao interna da AVL.

A BST manteve o formato recursivo do codigo original. Em entradas ordenadas muito grandes, ela forma uma cadeia e pode esgotar a pilha de chamadas. O experimento oficial de ordem usa 1.000 registros e foi verificado nesse tamanho.
