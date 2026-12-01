Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Classificação de mão de pôquer

## API pública

Classe `Mao` no pacote `br.com.poquer`.

```java
public Mao(java.util.List<ValorCarta> valores, java.util.List<Naipe> naipes)
public ClassificacaoMao classificar() // método de Mao
```

O enum `ValorCarta` contém `AS`, `DOIS`, `TRES`, `QUATRO`, `CINCO`, `SEIS`, `SETE`, `OITO`, `NOVE`, `DEZ`, `VALETE`, `DAMA` e `REI`. O enum `Naipe` contém `COPAS`, `OUROS`, `PAUS` e `ESPADAS`.

## Código

`src/main/java/br/com/poquer/ClassificacaoMao.java`

```java
package br.com.poquer;

public enum ClassificacaoMao {
    SEQUENCIA_REAL_DO_MESMO_NAIPE, SEQUENCIA_DO_MESMO_NAIPE, QUADRA, TRINCA_E_PAR, CINCO_DO_MESMO_NAIPE,
    SEQUENCIA, TRINCA, DOIS_PARES, UM_PAR, CARTA_ALTA
}
```

`src/main/java/br/com/poquer/Mao.java`

```java
package br.com.poquer;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Mao {
    private final List<ValorCarta> valores;
    private final List<Naipe> naipes;

    public Mao(List<ValorCarta> valores, List<Naipe> naipes) {
        this.valores = List.copyOf(valores);
        this.naipes = List.copyOf(naipes);
        if (this.valores.size() != 5 || this.naipes.size() != 5) {
            throw new IllegalArgumentException("Uma mão deve conter cinco valores e cinco naipes");
        }

        Set<Map.Entry<ValorCarta, Naipe>> cartasDistintas = new HashSet<>();
        for (int indice = 0; indice < this.valores.size(); indice++) {
            if (!cartasDistintas.add(Map.entry(this.valores.get(indice), this.naipes.get(indice)))) {
                throw new IllegalArgumentException("Uma mão deve conter cinco cartas distintas");
            }
        }
    }

    public ClassificacaoMao classificar() {
        List<Integer> valoresOrdenados = valores.stream()
                .map(ValorCarta::numero).distinct().sorted().toList();
        boolean sequenciaAltaComAs = valoresOrdenados.equals(List.of(1, 10, 11, 12, 13));
        boolean sequencia = sequenciaAltaComAs
                || (valoresOrdenados.size() == 5 && valoresOrdenados.get(4) - valoresOrdenados.get(0) == 4);
        boolean mesmoNaipe = naipes.stream().allMatch(naipe -> naipe == naipes.get(0));

        int[] frequencias = new int[14];
        for (ValorCarta valor : valores) {
            frequencias[valor.numero()]++;
        }
        int pares = 0;
        int maiorFrequencia = 0;
        for (int frequencia : frequencias) {
            if (frequencia == 2) {
                pares++;
            }
            maiorFrequencia = Math.max(maiorFrequencia, frequencia);
        }

        if (mesmoNaipe && sequenciaAltaComAs) {
            return ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE;
        }
        if (mesmoNaipe && sequencia) {
            return ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE;
        }
        if (maiorFrequencia == 4) {
            return ClassificacaoMao.QUADRA;
        }
        if (maiorFrequencia == 3 && pares == 1) {
            return ClassificacaoMao.TRINCA_E_PAR;
        }
        if (mesmoNaipe) {
            return ClassificacaoMao.CINCO_DO_MESMO_NAIPE;
        }
        if (sequencia) {
            return ClassificacaoMao.SEQUENCIA;
        }
        if (maiorFrequencia == 3) {
            return ClassificacaoMao.TRINCA;
        }
        if (pares == 2) {
            return ClassificacaoMao.DOIS_PARES;
        }
        if (pares == 1) {
            return ClassificacaoMao.UM_PAR;
        }
        return ClassificacaoMao.CARTA_ALTA;
    }
}
```

`src/main/java/br/com/poquer/Naipe.java`

```java
package br.com.poquer;

public enum Naipe {
    COPAS, OUROS, PAUS, ESPADAS
}
```

`src/main/java/br/com/poquer/ValorCarta.java`

```java
package br.com.poquer;

public enum ValorCarta {
    AS(1), DOIS(2), TRES(3), QUATRO(4), CINCO(5), SEIS(6), SETE(7),
    OITO(8), NOVE(9), DEZ(10), VALETE(11), DAMA(12), REI(13);

    private final int numero;

    ValorCarta(int numero) {
        this.numero = numero;
    }

    int numero() {
        return numero;
    }
}
```

## Especificação

### Entradas válidas

Passe duas listas com cinco elementos cada. `valores[i]` e `naipes[i]` formam uma carta. Os cinco pares devem ser distintos. A ordem da mão é livre, desde que valor e naipe de cada carta permaneçam juntos ao reordenar as listas.

### Resultados e exceções

Uma sequência tem cinco valores consecutivos distintos. O ás pode ocupar a primeira posição na sequência mais baixa ou a última na sequência mais alta. Em outras posições, a passagem de rei para ás quebra a sequência.

O método devolve a primeira classificação aplicável, nesta ordem de prioridade:

1. `SEQUENCIA_REAL_DO_MESMO_NAIPE` — 10–J–Q–K–A do mesmo naipe.
2. `SEQUENCIA_DO_MESMO_NAIPE` — sequência do mesmo naipe.
3. `QUADRA` — quatro cartas do mesmo valor.
4. `TRINCA_E_PAR` — três cartas de um valor e duas de outro.
5. `CINCO_DO_MESMO_NAIPE` — cinco cartas do mesmo naipe sem sequência.
6. `SEQUENCIA` — sequência com mais de um naipe.
7. `TRINCA` — três cartas do mesmo valor.
8. `DOIS_PARES` — dois pares de valores distintos.
9. `UM_PAR` — duas cartas do mesmo valor.
10. `CARTA_ALTA` — demais mãos.

Lista nula ou elemento nulo provoca `NullPointerException`. Lista com tamanho diferente de cinco ou par de valor e naipe repetido provoca `IllegalArgumentException`.

## Análise

# Critérios de teste — poquer



### Análise caixa-preta do grupo


#### Classes de equivalência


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


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| Construtor `Mao`, cópia das listas | `List.copyOf(valores)` e `List.copyOf(naipes)` são executados antes de qualquer validação e lançam `NullPointerException` para lista nula ou com elemento nulo. Por isso, um nulo dispara `NullPointerException` mesmo quando o tamanho da lista também é inválido. A lista de valores é copiada antes da de naipes. | Lista de valores nula, lista de naipes nula, elemento nulo em cada lista (inclusive em lista de tamanho diferente de 5) e listas sem nulos (segue para a validação do tamanho). |
| Construtor `Mao`, tamanho das listas | `valores.size() != 5 \|\| naipes.size() != 5` lança `IllegalArgumentException`. Por curto-circuito, o tamanho dos naipes só é avaliado quando a lista de valores tem 5 elementos. | Só a primeira condição verdadeira (valores com tamanho diferente de 5), só a segunda verdadeira (valores com 5 e naipes com tamanho diferente de 5) e ambas falsas, com listas menores e maiores que 5. |
| Construtor `Mao`, laço de cartas distintas | O laço percorre os índices e insere cada par (valor, naipe) em um conjunto; se `add` retorna falso, a carta é repetida e o construtor lança `IllegalArgumentException`, interrompendo o laço. | Laço completo sem repetição (as 5 iterações com `add` verdadeiro) e repetição detectada, incluindo repetição entre as primeiras cartas e com a última carta. |
| `classificar`, valores ordenados | Caminho sem decisão: os números dos valores (ÁS = 1, ..., REI = 13) são reduzidos a valores distintos e ordenados. A lista tem 5 elementos só quando não há valores repetidos. | Coberto pelas obrigações das decisões de sequência. |
| `classificar`, sequência alta com ás | `sequenciaAltaComAs` é verdadeira só quando os valores distintos ordenados são exatamente 1, 10, 11, 12 e 13 (10-J-Q-K-A em qualquer ordem). | Verdadeiro (10-J-Q-K-A) e falso. |
| `classificar`, sequência | `sequenciaAltaComAs \|\| (valoresOrdenados.size() == 5 && maior − menor == 4)`. Por curto-circuito, o tamanho só é avaliado quando não é a sequência alta com ás, e a diferença só é avaliada com 5 valores distintos. O ás vale 1, então A-2-3-4-5 é aceito pela diferença 4, e J-Q-K-A-2 é rejeitado (diferença 12). | Sequência alta com ás (primeira condição verdadeira); valores repetidos (tamanho diferente de 5, diferença não avaliada); 5 valores distintos com diferença diferente de 4 (inclusive passagem de rei para ás e quase sequência); 5 valores distintos com diferença 4 (inclusive A-2-3-4-5). |
| `classificar`, mesmo naipe | `allMatch` compara cada naipe com o da primeira carta; interrompe na primeira carta de naipe diferente. | Todos os naipes iguais e pelo menos um diferente, inclusive com a diferença só na última carta. |
| `classificar`, contagem de frequências | Laço sobre os valores incrementa um contador por número; um segundo laço percorre os 14 contadores, conta os pares (`frequencia == 2`) e guarda a maior frequência. Uma frequência 5 é impossível porque a mão válida não tem cartas repetidas. | Decisão `frequencia == 2` verdadeira e falsa, com zero, um e dois pares, e maior frequência 1, 2, 3 e 4. |
| `classificar`, SEQUENCIA_REAL_DO_MESMO_NAIPE | Primeira decisão: `mesmoNaipe && sequenciaAltaComAs`. Por curto-circuito, a sequência alta só é avaliada quando os naipes são iguais. | Decisão verdadeira; mesmo naipe sem sequência alta (segunda condição falsa); naipes diferentes com sequência alta (primeira condição falsa). |
| `classificar`, SEQUENCIA_DO_MESMO_NAIPE | Avaliada só quando a anterior é falsa: `mesmoNaipe && sequencia`. Com mesmo naipe, só chega aqui uma sequência que não é 10-J-Q-K-A. | Decisão verdadeira (inclusive A-2-3-4-5 e 9-10-J-Q-K do mesmo naipe); mesmo naipe sem sequência; naipes diferentes com sequência. |
| `classificar`, QUADRA | `maiorFrequencia == 4`. Só alcançável com naipes diferentes, porque valores repetidos impedem o mesmo naipe. | Verdadeiro e falso. |
| `classificar`, TRINCA_E_PAR | `maiorFrequencia == 3 && pares == 1`. Por curto-circuito, os pares só são avaliados com maior frequência 3. | Decisão verdadeira (3+2); maior frequência 3 sem par (3+1+1, segue até TRINCA); maior frequência diferente de 3 (segunda condição não avaliada). |
| `classificar`, CINCO_DO_MESMO_NAIPE | `mesmoNaipe`, alcançada só por mãos do mesmo naipe sem sequência, já que as sequências do mesmo naipe retornaram antes. | Verdadeiro (inclusive com passagem de rei para ás) e falso. |
| `classificar`, SEQUENCIA | `sequencia`, alcançada só por sequências com mais de um naipe. | Verdadeiro (ás baixo, sem ás e ás alto, com naipes diferentes) e falso. |
| `classificar`, TRINCA | `maiorFrequencia == 3`, alcançada só por 3+1+1, pois 3+2 retornou antes. | Verdadeiro e falso. |
| `classificar`, DOIS_PARES | `pares == 2`. | Verdadeiro (2+2+1) e falso. |
| `classificar`, UM_PAR e CARTA_ALTA | `pares == 1` retorna UM_PAR; caso contrário, o método retorna CARTA_ALTA (valores distintos, mais de um naipe, sem sequência). | Verdadeiro (2+1+1+1) e falso (CARTA_ALTA, inclusive passagem de rei para ás com naipes diferentes). |

A ordem das decisões em `classificar` segue a prioridade da especificação, e a classificação não depende da posição das cartas, pois usa valores ordenados, contagens e comparação de naipes.
