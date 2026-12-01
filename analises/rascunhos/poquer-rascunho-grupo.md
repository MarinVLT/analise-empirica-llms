# Critérios de teste — poquer

> Orientação: As linhas preenchidas usam um pedido fictício e servem para testar a montagem dos prompts. Substituam todas essas linhas pela análise da funcionalidade deste arquivo antes de preparar o plano oficial. Acrescentem uma linha por classe, fronteira, regra ou obrigação de cobertura. Se um critério não se aplicar, substituam sua tabela por uma justificativa breve.

> Orientação: Registrem somente os critérios e seus resultados de análise. A LLM escolhe os valores de entrada para cada caso, determina o resultado esperado e escreve os testes JUnit.

### Análise caixa-preta do grupo

> Orientação: Usem a especificação como fonte. Considerem a composição da mão, os naipes, as repetições e as posições permitidas do ás.

#### Classes de equivalência

> Orientação: Informem o parâmetro ou regra, deem um nome à classe e descrevam a faixa ou propriedade que inclui seus membros. Registrem classes válidas e inválidas quando previstas.

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Valor da carta | Valores do enum | AS, DOIS, TRES, QUATRO, CINCO, SEIS, SETE, OITO, NOVE, DEZ, VALETE (J), DAMA (Q) e REI (K) |
| Naipe da carta | Naipes do enum | COPAS, OUROS, PAUS e ESPADAS |
| Carta | Par valor e naipe | Carta = (valores[i] e naipes[i]) |
| Classificação | SEQUENCIA_REAL_DO_MESMO_NAIPE | Naipes devem ser iguais; valores devem ser 10–J–Q–K–A; nenhuma carta deve ser a mesma |
| Classificação | SEQUENCIA_DO_MESMO_NAIPE | Naipes devem ser iguais; valores devem ser em sequência; nenhuma carta deve ser a mesma |
| Classificação | QUADRA | 4 cartas devem ter o mesmo valor; os naipes das cartas de mesmo valor devem ser distintos; nenhuma carta deve ser a mesma |
| Classificação | TRINCA_E_PAR | 3 cartas devem ter o mesmo valor (naipes diferentes) e 2 de outro valor (naipes diferentes); nenhuma carta deve ser a mesma |
| Classificação | CINCO_DO_MESMO_NAIPE | 5 naipes iguais; valores devem ser distintos; sem sequência; nenhuma carta deve ser a mesma |
| Classificação | SEQUENCIA | 5 naipes iguais; valores devem ser distintos; em sequência; nenhuma carta deve ser a mesma |
| Classificação | TRINCA | Pelo menos 3 cartas de mesmo valor e naipes diferentes; nenhuma carta deve ser a mesma |
| Classificação | DOIS_PARES | Pelo menos 2 cartas de mesmo valor e naipes diferentes (par 1) e 2 cartas de mesmo valor e naipes diferentes (par 2); nenhuma carta deve ser a mesma |
| Classificação | UM_PAR | Pelo menos 2 cartas de mesmo valor e naipes diferentes; nenhuma carta deve ser a mesma |
| Classificação | CARTA_ALTA | Demais mãos; nenhuma carta deve ser a mesma |
| Entradas inválidas | Nulos | Lista nula ou elemento nulo provoca NullPointerException |
| Entradas inválidas | Tamanho ou repetição | Lista com tamanho diferente de cinco ou par de valor e naipe repetido provoca IllegalArgumentException |
| Valores iguais | 5 | (sem classificação associada) |
| Valores iguais | 4 | QUADRA |
| Valores iguais | 3 | TRINCA_E_PAR, TRINCA |
| Valores iguais | 2 | TRINCA_E_PAR, UM_PAR |
| Valores iguais | 2 e 2 | DOIS_PARES |
| Valores distintos | 5 | SEQUENCIA_REAL_DO_MESMO_NAIPE, SEQUENCIA_DO_MESMO_NAIPE, CINCO_DO_MESMO_NAIPE, SEQUENCIA |
| Naipes iguais | 5 | SEQUENCIA_REAL_DO_MESMO_NAIPE, SEQUENCIA_DO_MESMO_NAIPE, CINCO_DO_MESMO_NAIPE, SEQUENCIA |
| Naipes distintos | 4 | QUADRA |
| Naipes distintos | 3 | TRINCA_E_PAR, TRINCA |
| Naipes distintos | 2 | TRINCA_E_PAR, UM_PAR |
| Naipes distintos | 2 e 2 | DOIS_PARES |
| Sequência | Com sequência definida | SEQUENCIA_REAL_DO_MESMO_NAIPE |
| Sequência | Em sequência | SEQUENCIA_DO_MESMO_NAIPE, SEQUENCIA |
| Sequência | Sem sequência | CINCO_DO_MESMO_NAIPE e o resto |

Pela distribuição dá para perceber que a quantidade de naipes e valores, quanto a eles deverem ser os mesmos, é inversamente proporcional. O que diferencia SEQUENCIA_REAL_DO_MESMO_NAIPE de SEQUENCIA_DO_MESMO_NAIPE é a sequência definida. Apenas SEQUENCIA_DO_MESMO_NAIPE e SEQUENCIA levam em conta a sequência da mão; as demais mãos não precisam seguir sequência.

#### Valores-limite

> Orientação: Indiquem o valor onde muda a validade ou o comportamento e descrevam as classes que ele separa. Esclareçam a qual classe pertence o próprio limite.

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Sequência | Sequência | SEQUENCIA_REAL_DO_MESMO_NAIPE, SEQUENCIA_DO_MESMO_NAIPE, CINCO_DO_MESMO_NAIPE e CINCO_DO_MESMO_NAIPE |

#### Tabela de decisão

> Orientação: Uma linha descreve uma combinação geral de condições e a ação que a especificação prevê. Usem estados ou categorias, como condição satisfeita, condição insatisfeita ou indiferente, quando couber.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| POQ-01 | Valores iguais: indiferente; valores distintos: 5; naipes iguais: 5; naipes distintos: indiferente; com sequência definida | SEQUENCIA_REAL_DO_MESMO_NAIPE |
| POQ-02 | Valores iguais: indiferente; valores distintos: 5; naipes iguais: 5; naipes distintos: indiferente; em sequência | SEQUENCIA_DO_MESMO_NAIPE |
| POQ-03 | Valores iguais: indiferente; valores distintos: 5; naipes iguais: 5; naipes distintos: indiferente; sequência: indiferente | CINCO_DO_MESMO_NAIPE |
| POQ-04 | Valores iguais: indiferente; valores distintos: 5; naipes iguais: indiferente; naipes distintos: >= 2; em sequência | SEQUENCIA |
| POQ-05 | Valores iguais: 4; valores distintos: indiferente; naipes iguais: indiferente; naipes distintos: 4; sequência: indiferente | QUADRA |
| POQ-06 | Valores iguais: 3 e 2; valores distintos: indiferente; naipes iguais: indiferente; naipes distintos: 3 e 2; sequência: indiferente | TRINCA_E_PAR |
| POQ-07 | Valores iguais: 3; valores distintos: indiferente; naipes iguais: indiferente; naipes distintos: 3; sequência: indiferente | TRINCA |
| POQ-08 | Valores iguais: 2 e 2; valores distintos: indiferente; naipes iguais: indiferente; naipes distintos: 2 e 2; sequência: indiferente | DOIS_PARES |
| POQ-09 | Valores iguais: 2; valores distintos: indiferente; naipes iguais: indiferente; naipes distintos: 2; sequência: indiferente | UM_PAR |

### Análise caixa-branca do grupo

> Orientação: Usem o código de produção. Na primeira coluna, indiquem o método e o trecho ou a decisão. Na segunda, descrevam em linguagem natural como a decisão, condição ou caminho funciona. Na terceira, indiquem quais resultados de decisão, ramos ou caminhos a suíte deve exercitar. Se houver curto-circuito, indiquem quando uma condição posterior chega a ser avaliada.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| PENDENTE | PENDENTE | PENDENTE |
