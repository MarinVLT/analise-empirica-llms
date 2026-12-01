# Critérios de teste — poquer

> Orientação: As linhas preenchidas usam um pedido fictício e servem para testar a montagem dos prompts. Substituam todas essas linhas pela análise da funcionalidade deste arquivo antes de preparar o plano oficial. Acrescentem uma linha por classe, fronteira, regra ou obrigação de cobertura. Se um critério não se aplicar, substituam sua tabela por uma justificativa breve.

> Orientação: Registrem somente os critérios e seus resultados de análise. A LLM escolhe os valores de entrada para cada caso, determina o resultado esperado e escreve os testes JUnit.

### Análise caixa-preta do grupo

> Orientação: Usem a especificação como fonte. Considerem a composição da mão, os naipes, as repetições e as posições permitidas do ás.

#### Classes de equivalência

> Orientação: Informem o parâmetro ou regra, deem um nome à classe e descrevam a faixa ou propriedade que inclui seus membros. Registrem classes válidas e inválidas quando previstas.

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Entradas | Válidas | Duas listas com 5 elementos não nulos cada; carta = (valores[i], naipes[i]); as 5 cartas são distintas |
| Lista de valores | Inválida: nula | Lista de valores nula → `NullPointerException` |
| Lista de naipes | Inválida: nula | Lista de naipes nula → `NullPointerException` |
| Elemento da lista de valores | Inválido: nulo | Algum valor nulo → `NullPointerException` |
| Elemento da lista de naipes | Inválido: nulo | Algum naipe nulo → `NullPointerException` |
| Tamanho das listas | Inválido: menor que 5 | Lista com menos de 5 elementos → `IllegalArgumentException` |
| Tamanho das listas | Inválido: maior que 5 | Lista com mais de 5 elementos → `IllegalArgumentException` |
| Tamanho das listas | Inválido: tamanhos diferentes entre si | Uma lista com 5 elementos e a outra com tamanho diferente → `IllegalArgumentException` |
| Cartas | Inválida: carta repetida | Dois índices com o mesmo par valor e naipe → `IllegalArgumentException` |
| Padrão de repetição de valores | Todos distintos | 5 valores diferentes (1+1+1+1+1) |
| Padrão de repetição de valores | Um par | Exatamente 2 cartas de um valor e as outras 3 com valores distintos entre si e do par (2+1+1+1) |
| Padrão de repetição de valores | Dois pares | 2 cartas de um valor, 2 de outro e 1 de um terceiro valor (2+2+1) |
| Padrão de repetição de valores | Trinca | Exatamente 3 cartas de um valor e as outras 2 com valores distintos entre si (3+1+1) |
| Padrão de repetição de valores | Trinca e par | 3 cartas de um valor e 2 de outro (3+2) |
| Padrão de repetição de valores | Quadra | 4 cartas de um valor e 1 de outro (4+1) |
| Padrão de repetição de valores | Cinco valores iguais (impossível) | Só há 4 naipes, então 5 cartas de mesmo valor exigem carta repetida → `IllegalArgumentException` |
| Naipes | Mesmo naipe | As 5 cartas têm o mesmo naipe (só possível com valores todos distintos) |
| Naipes | Mais de um naipe | Pelo menos dois naipes diferentes na mão |
| Sequência (valores todos distintos) | Sem sequência | Os 5 valores não são consecutivos |
| Sequência (valores todos distintos) | Sequência com ás baixo | A-2-3-4-5 |
| Sequência (valores todos distintos) | Sequência sem ás | 5 valores consecutivos entre 2 e K (de 2-3-4-5-6 até 9-10-J-Q-K) |
| Sequência (valores todos distintos) | Sequência com ás alto | 10-J-Q-K-A |
| Sequência (valores todos distintos) | Passagem de rei para ás no meio | J-Q-K-A-2, Q-K-A-2-3 e K-A-2-3-4 não são sequência |
| Ordem das cartas | Qualquer permutação | Reordenar as cartas, mantendo cada valor com seu naipe, não altera a classificação |

Com valores repetidos, a mão não pode ser do mesmo naipe nem sequência, porque cartas de mesmo valor têm naipes diferentes e a sequência exige valores distintos. O que diferencia SEQUENCIA_REAL_DO_MESMO_NAIPE de SEQUENCIA_DO_MESMO_NAIPE é a sequência específica 10-J-Q-K-A.

#### Valores-limite

> Orientação: Indiquem o valor onde muda a validade ou o comportamento e descrevam as classes que ele separa. Esclareçam a qual classe pertence o próprio limite.

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Tamanho das listas | 5 | 4 elementos é inválido; 5 é válido; 6 é inválido. |
| Cartas repetidas | 1 repetição | 5 cartas distintas é válido; 4 cartas distintas e 1 repetida é inválido. |
| Ás como menor valor | A-2-3-4-5 | Limite inferior da sequência: é sequência (SEQUENCIA_DO_MESMO_NAIPE se mesmo naipe, SEQUENCIA caso contrário). |
| Ás como maior valor | 10-J-Q-K-A | Limite superior da sequência: é sequência; com mesmo naipe é SEQUENCIA_REAL_DO_MESMO_NAIPE. |
| Passagem de rei para ás | J-Q-K-A-2 (e Q-K-A-2-3, K-A-2-3-4) | Não é sequência: com mesmo naipe é CINCO_DO_MESMO_NAIPE; com mais de um naipe é CARTA_ALTA. |
| Sequência mais alta sem ás | 9-10-J-Q-K | Com mesmo naipe é SEQUENCIA_DO_MESMO_NAIPE (não é real); separa as duas classificações de sequência do mesmo naipe. |
| Quase sequência | 4 valores consecutivos e 1 não consecutivo | Não é sequência; separa SEQUENCIA de CARTA_ALTA e SEQUENCIA_DO_MESMO_NAIPE de CINCO_DO_MESMO_NAIPE. |
| Quantidade de cartas do mesmo naipe | 5 | 5 do mesmo naipe pertence a "mesmo naipe"; 4 do mesmo naipe e 1 diferente pertence a "mais de um naipe". |

#### Tabela de decisão

> Orientação: Uma linha descreve uma combinação geral de condições e a ação que a especificação prevê. Usem estados ou categorias, como condição satisfeita, condição insatisfeita ou indiferente, quando couber.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| POQ-01 | Valores todos distintos; mesmo naipe; sequência com ás alto (10-J-Q-K-A) | SEQUENCIA_REAL_DO_MESMO_NAIPE |
| POQ-02 | Valores todos distintos; mesmo naipe; sequência com ás baixo ou sem ás | SEQUENCIA_DO_MESMO_NAIPE |
| POQ-03 | Padrão 4+1; naipes: indiferente | QUADRA |
| POQ-04 | Padrão 3+2; naipes: indiferente | TRINCA_E_PAR |
| POQ-05 | Valores todos distintos; mesmo naipe; sem sequência (inclui passagem de rei para ás no meio) | CINCO_DO_MESMO_NAIPE |
| POQ-06 | Valores todos distintos; mais de um naipe; sequência com ás baixo, sem ás ou com ás alto | SEQUENCIA |
| POQ-07 | Padrão 3+1+1; naipes: indiferente | TRINCA |
| POQ-08 | Padrão 2+2+1; naipes: indiferente | DOIS_PARES |
| POQ-09 | Padrão 2+1+1+1; naipes: indiferente | UM_PAR |
| POQ-10 | Valores todos distintos; mais de um naipe; sem sequência (inclui passagem de rei para ás no meio) | CARTA_ALTA |
| POQ-11 | Mesma mão de qualquer regra acima com as cartas em outra ordem | Mesma classificação da ordem original |
| POQ-E1 | Lista de valores ou de naipes nula | `NullPointerException` |
| POQ-E2 | Algum elemento nulo em uma das listas; tamanhos iguais a 5 | `NullPointerException` |
| POQ-E3 | Alguma lista com tamanho diferente de 5 (inclusive listas de tamanhos diferentes entre si); sem nulos | `IllegalArgumentException` |
| POQ-E4 | Listas de tamanho 5 sem nulos e com par valor e naipe repetido | `IllegalArgumentException` |

O método devolve a primeira classificação aplicável na ordem de prioridade da especificação. Uma sequência 10-J-Q-K-A do mesmo naipe também satisfaz SEQUENCIA_DO_MESMO_NAIPE, CINCO_DO_MESMO_NAIPE e SEQUENCIA, mas o resultado é SEQUENCIA_REAL_DO_MESMO_NAIPE; uma sequência do mesmo naipe também satisfaz CINCO_DO_MESMO_NAIPE e SEQUENCIA, mas o resultado é SEQUENCIA_DO_MESMO_NAIPE. TRINCA_E_PAR contém uma trinca e um par, mas o resultado é TRINCA_E_PAR.

### Análise caixa-branca do grupo

> Orientação: Usem o código de produção. Na primeira coluna, indiquem o método e o trecho ou a decisão. Na segunda, descrevam em linguagem natural como a decisão, condição ou caminho funciona. Na terceira, indiquem quais resultados de decisão, ramos ou caminhos a suíte deve exercitar. Se houver curto-circuito, indiquem quando uma condição posterior chega a ser avaliada.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| PENDENTE | PENDENTE | PENDENTE |
