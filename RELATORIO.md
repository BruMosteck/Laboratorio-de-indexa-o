# Laboratório Experimental de Indexação

Bruno Simcka Mosteck - RA 43748

## Como o projeto funciona

O projeto compara três formas de guardar e consultar os mesmos registros: Tabela Hash, BST e AVL. As estruturas foram implementadas com nós próprios e usam o id para identificar cada registro. Nos experimentos, todas recebem os mesmos dados. Se um id for inserido novamente, o registro anterior é atualizado.

Na Hash, a posição de cada registro é calculada com Math.floorMod(id, capacidade). Quando dois ids caem na mesma posição, eles ficam em uma lista encadeada. A tabela tem capacidade para 15.000 posições nos experimentos. Já a BST e a AVL organizam os registros pela ordem dos ids. A AVL também faz rotações para manter a árvore equilibrada.

As classes fornecidas pelo professor foram mantidas sem alterações. Os experimentos são executados separadamente das operações manuais do menu. Antes de medir as buscas e as consultas, os contadores são zerados. No teste de ordem de inserção, a contagem começa com cada árvore vazia.

Uma inspeção corresponde a uma chave examinada. Cada rotação simples soma uma rotação ao contador, e uma rotação dupla soma duas. A altura é medida em arestas: uma árvore vazia tem altura -1, e uma árvore com apenas a raiz tem altura 0.

## Experimento 1 - Busca exata

O primeiro teste usou 10.000 registros gerados por gerarAleatorio(10000). Foram feitas 1.000 buscas em cada estrutura: 800 pelos ids das primeiras 800 posições do vetor e 200 pelos ids de 10.001 a 10.200, que não estão nos dados. A sequência de buscas foi a mesma para as três estruturas.

| Estrutura | Buscas | Encontrados | Média de inspeções | Máximo | Altura |
| --- | --- | --- | --- | --- | --- |
| Hash | 1.000 | 800 | 0,800 | 1 | - |
| BST | 1.000 | 800 | 11,680 | 25 | 35 |
| AVL | 1.000 | 800 | 10,613 | 15 | 15 |

A Hash não teve colisões na montagem. Com 10.000 registros e 15.000 posições, o fator de carga ficou em 0,6667. Nesse conjunto, cada id ocupa uma posição diferente. As buscas por ids inexistentes chegam a posições vazias e não examinam nenhuma chave. Isso explica a média abaixo de 1: ela representa chaves examinadas, e não o tempo total da busca.

A AVL ficou mais baixa que a BST e precisou de menos inspeções na busca mais longa. A entrada aleatória ajudou a BST a evitar uma sequência de nós, mas não garantiu o mesmo equilíbrio da AVL.

## Experimento 2 - Ordem de inserção

Neste teste, os mesmos 1.000 registros foram inseridos em três ordens: aleatória, crescente e decrescente. Os dados vieram dos métodos correspondentes do gerador. Para cada ordem, foram criadas árvores novas.

| Ordem | Altura BST | Inspeções BST | Altura AVL | Inspeções AVL | Rotações AVL |
| --- | --- | --- | --- | --- | --- |
| Aleatória | 23 | 12.373 | 11 | 8.750 | 687 |
| Crescente | 999 | 499.500 | 9 | 8.977 | 990 |
| Decrescente | 999 | 499.500 | 9 | 8.977 | 990 |

Com os ids em ordem crescente ou decrescente, cada novo registro da BST foi colocado em uma ponta da árvore. No final, ela ficou parecida com uma lista de 1.000 nós, com altura 999. Ao todo, as inserções exigiram 499.500 visitas a nós.

A AVL corrigiu os desequilíbrios com rotações durante as inserções. Mesmo recebendo os mesmos registros, terminou com altura 9 nas duas ordens. As rotações deram um trabalho adicional, mas evitaram caminhos tão longos quanto os da BST.

## Experimento 3 - Intervalo

As três estruturas receberam os mesmos 10.000 registros aleatórios. Depois, foi feita uma consulta pelos ids de 4.000 a 6.000, incluindo os dois limites. Cada estrutura encontrou os 2.001 registros esperados.

| Estrutura | Registros encontrados | Inspeções | Como produz os resultados |
| --- | --- | --- | --- |
| Hash | 2.001 | 10.000 | Varredura dos buckets e das cadeias |
| BST | 2.001 | 2.025 | Percurso com poda, em ordem crescente |
| AVL | 2.001 | 2.009 | Percurso com poda, em ordem crescente |

A BST e a AVL aproveitaram a ordem dos ids para deixar de visitar partes da árvore que estavam fora do intervalo. A Hash precisou examinar todas as chaves armazenadas. O programa também passou pelas posições vazias da tabela, mas elas não entraram na contagem de inspeções porque não tinham uma chave para comparar.

Neste conjunto, os resultados da Hash também saíram em ordem crescente. Isso aconteceu porque os ids positivos são menores que a capacidade e coincidem com as posições da tabela. Essa ordem não é garantida pela Hash: com outros ids ou com colisões, o resultado pode ser diferente. Nenhuma ordenação pronta foi aplicada à saída.

## Experimento 4 - Crescimento da entrada

O teste de busca foi repetido com 1.000, 5.000 e 10.000 registros, sempre usando gerarAleatorio(quantidade). Em cada tamanho, foram feitas 1.000 buscas por estrutura: 800 pelos ids das primeiras posições do vetor e 200 por ids consecutivos acima do maior id. Todas encontraram os 800 registros existentes.

| Registros | Estrutura | Média de inspeções | Máximo | Altura | Fator de carga Hash | Colisões Hash |
| --- | --- | --- | --- | --- | --- | --- |
| 1.000 | Hash | 0,800 | 1 | - | 0,0667 | 0 |
| 1.000 | BST | 12,136 | 24 | 23 | - | - |
| 1.000 | AVL | 9,111 | 11 | 11 | - | - |
| 5.000 | Hash | 0,800 | 1 | - | 0,3333 | 0 |
| 5.000 | BST | 10,588 | 21 | 28 | - | - |
| 5.000 | AVL | 10,273 | 14 | 14 | - | - |
| 10.000 | Hash | 0,800 | 1 | - | 0,6667 | 0 |
| 10.000 | BST | 11,680 | 25 | 35 | - | - |
| 10.000 | AVL | 10,613 | 15 | 15 | - | - |

A média da Hash permaneceu igual nos três tamanhos. Os ids continuaram ocupando posições diferentes, e as buscas sem resultado chegaram a posições vazias. O fator de carga aumentou, mas não houve colisões. Esse resultado depende dos dados e da função hash utilizada; ele não se repete necessariamente com outras entradas.

Na AVL, a altura passou de 11 para 14 e depois para 15, aumentando pouco em relação à quantidade de registros. Na BST, a média de inspeções não cresceu em todas as etapas. Isso ocorre porque cada tamanho usa uma ordem aleatória diferente, embora reproduzível, e as buscas percorrem caminhos diferentes. Além disso, os ids inexistentes, por serem maiores que todos os armazenados, seguem sempre para a direita. Por isso, a média das buscas não acompanha obrigatoriamente a altura máxima da árvore.

## Cenários de uso

**A - Muitas buscas exatas:** escolheria a Hash, com uma capacidade e uma função adequadas aos dados. Ela precisou de poucas inspeções por busca nos testes. Ainda assim, muitas colisões ou uma carga elevada podem aumentar o trabalho, pois uma busca pode precisar percorrer vários registros da mesma lista.

**B - Resultados ordenados e consultas por intervalo:** escolheria a AVL. Ela permite listar os ids em ordem crescente e evitar partes da árvore que estão fora da faixa consultada. A BST também permite essas operações, mas pode ficar muito alta dependendo da ordem de inserção.

**C - Inserções e remoções frequentes com dados ordenados:** escolheria a AVL. Ela ajusta o equilíbrio depois dessas operações e reduz a dependência da ordem de chegada dos registros. As rotações têm um custo, mas ajudam a manter as buscas, inserções e remoções eficientes conforme a quantidade de dados aumenta, com custo O(log n).

**Nova consulta por faixa de pontuação:** as estruturas atuais usam o id como chave, então a ordem delas não ajuda a localizar faixas de pontuação. Uma solução seria criar outro índice AVL, organizado por pontuação e id. O id serviria para diferenciar registros com a mesma pontuação. Ao inserir, atualizar ou remover um registro, seria necessário atualizar os dois índices.

## Testes realizados e limitações

Os testes incluíram estruturas vazias, ids repetidos, remoção de ids inexistentes, remoção da raiz e de nós com diferentes quantidades de filhos. Também foram verificados colisões na Hash, ids negativos, o menor valor inteiro, intervalos sem resultados e os quatro casos de rotação da AVL. Em mais 3.000 operações aleatórias, os resultados foram comparados com os registros esperados, e a ordem, as alturas e o equilíbrio da AVL foram conferidos após cada operação. O menu também foi testado com geração de dados, atualização, busca, remoção, consulta por intervalo, métricas e entradas inválidas.

A BST manteve os métodos recursivos do projeto original. Com uma entrada ordenada muito maior que a do experimento oficial, ela pode atingir o limite da pilha de chamadas. A Hash tem capacidade fixa e não aumenta de tamanho automaticamente.

## Conclusão

Os testes mostraram que a escolha da estrutura depende do que o sistema precisa fazer. A Hash funcionou bem nas buscas exatas deste conjunto. Para listar registros em ordem e consultar intervalos, as árvores foram mais adequadas. A BST foi bastante afetada pela ordem de inserção, enquanto a AVL manteve alturas menores com o uso de rotações.
