Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Consolidação parcial acadêmica

## API pública

Classe `ConsolidacaoParcial` no pacote `br.com.academico`.

```java
public static SituacaoAcademica consolidarParcialmente(
    Float nota1, Float nota2, Float nota3, Integer frequencia)
```

O enum de retorno `SituacaoAcademica` contém `REMF`, `REPF`, `REP`, `APR`, `APRN` e `REC`.

## Código

`src/main/java/br/com/academico/ConsolidacaoParcial.java`

```java
package br.com.academico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ConsolidacaoParcial {
    public static SituacaoAcademica consolidarParcialmente(
            Float nota1, Float nota2, Float nota3, Integer frequencia) {
        Objects.requireNonNull(frequencia, "frequencia");
        if (frequencia < 0 || frequencia > 100) {
            throw new IllegalArgumentException("Frequência deve estar entre 0 e 100");
        }

        BigDecimal primeira = arredondarNota(nota1);
        BigDecimal segunda = arredondarNota(nota2);
        BigDecimal terceira = arredondarNota(nota3);
        BigDecimal media = primeira.add(segunda).add(terceira)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);

        if (media.compareTo(BigDecimal.valueOf(3)) < 0) {
            return frequencia < 75 ? SituacaoAcademica.REMF : SituacaoAcademica.REP;
        }
        if (frequencia < 75) {
            return SituacaoAcademica.REPF;
        }
        if (media.compareTo(BigDecimal.valueOf(7)) >= 0) {
            return SituacaoAcademica.APR;
        }
        BigDecimal menorNota = primeira.min(segunda).min(terceira);
        if (media.compareTo(BigDecimal.valueOf(5)) >= 0 && menorNota.compareTo(BigDecimal.valueOf(3)) >= 0) {
            return SituacaoAcademica.APRN;
        }
        return SituacaoAcademica.REC;
    }

    private static BigDecimal arredondarNota(Float nota) {
        Objects.requireNonNull(nota, "nota");
        if (!Float.isFinite(nota) || nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota deve ser finita e estar entre 0 e 10");
        }
        return new BigDecimal(nota.toString()).setScale(1, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/academico/SituacaoAcademica.java`

```java
package br.com.academico;

public enum SituacaoAcademica {
    REPF, REP, REC, APR, APRN, REMF
}
```

## Especificação

### Entradas válidas

As três notas devem ser finitas e pertencer a [0, 10]. A frequência, em porcentagem inteira já calculada sobre a base aplicável, deve pertencer a [0, 100].

### Resultados e exceções

Cada nota é arredondada para uma casa decimal com `HALF_UP`. A média aritmética dessas três notas também é arredondada para uma casa decimal com `HALF_UP`. As decisões usam os valores arredondados.

| Condição | `SituacaoAcademica` |
|---|---|
| Frequência abaixo de 75% e média menor que 3 | `REMF` — reprovado por média e faltas |
| Frequência abaixo de 75% e média de pelo menos 3 | `REPF` — reprovado por faltas |
| Frequência de pelo menos 75% e média menor que 3 | `REP` — reprovado por média |
| Frequência de pelo menos 75% e média de pelo menos 7 | `APR` — aprovado por média |
| Frequência de pelo menos 75%, média de 5 até abaixo de 7 e todas as notas de pelo menos 3 | `APRN` — aprovado por notas |
| Frequência de pelo menos 75% e demais casos com média de pelo menos 3 | `REC` — em recuperação |

Para entradas com um único argumento inválido, nulos provocam `NullPointerException` e valores fora do domínio, incluindo notas não finitas, provocam `IllegalArgumentException`.

## Análise

# Critérios de teste — academico



### Análise caixa-preta do grupo


#### Classes de equivalência


| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Nota (cada uma: `nota1`, `nota2`, `nota3`) | Válida | Valor finito em [0, 10] |
| Nota (cada uma) | Inválida: abaixo do domínio | Nota < 0 → `IllegalArgumentException` |
| Nota (cada uma) | Inválida: acima do domínio | Nota > 10 → `IllegalArgumentException` |
| Nota (cada uma) | Inválida: não finita | NaN, +infinito ou −infinito → `IllegalArgumentException` |
| Nota (cada uma) | Inválida: nula | Nota nula → `NullPointerException` |
| Frequência | Válida | Inteiro em [0, 100] |
| Frequência | Inválida: abaixo do domínio | Frequência < 0 → `IllegalArgumentException` |
| Frequência | Inválida: acima do domínio | Frequência > 100 → `IllegalArgumentException` |
| Frequência | Inválida: nula | Frequência nula → `NullPointerException` |
| Frequência válida | Abaixo do mínimo | [0, 75) |
| Frequência válida | Mínimo atingido | [75, 100] |
| Média arredondada | Abaixo de 3 | Média < 3 |
| Média arredondada | De 3 até abaixo de 5 | 3 ≤ média < 5 |
| Média arredondada | De 5 até abaixo de 7 | 5 ≤ média < 7 |
| Média arredondada | A partir de 7 | Média ≥ 7 |
| Notas arredondadas | Todas as notas a partir de 3 | As três notas arredondadas ≥ 3 |
| Notas arredondadas | Pelo menos uma nota abaixo de 3 | Alguma nota arredondada < 3 |

As classes inválidas valem para cada uma das quatro entradas, com um único argumento inválido por caso e os demais válidos; a especificação não define o resultado com mais de um argumento inválido. Critérios que definem a situação acadêmica: frequência, média e notas. As notas individuais só influenciam o resultado quando a frequência atinge o mínimo e a média está em [5, 7), separando APRN de REC.

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Nota (domínio) | 0 | Abaixo de 0 é inválido; 0 é válido. |
| Nota (domínio) | 10 | 10 é válido; acima de 10 é inválido. |
| Frequência (domínio) | 0 | Abaixo de 0 é inválido; 0 é válido (abaixo do mínimo). |
| Frequência (domínio) | 100 | 100 é válido (mínimo atingido); acima de 100 é inválido. |
| Frequência | 75 | 74 está abaixo do mínimo; 75 pertence a mínimo atingido. |
| Média arredondada | 3 | 2,9 pertence a média < 3; 3,0 pertence a [3, 5). |
| Média arredondada | 5 | 4,9 pertence a [3, 5); 5,0 pertence a [5, 7). |
| Média arredondada | 7 | 6,9 pertence a [5, 7); 7,0 pertence a média ≥ 7. |
| Nota arredondada (condição das notas) | 3 | 2,9 não satisfaz "todas as notas ≥ 3"; 3,0 satisfaz. |
| Arredondamento da nota (`HALF_UP`, uma casa) | Segunda casa decimal igual a 5 | Valores cuja segunda casa é 5 sobem (ex.: fronteira entre 2,94 → 2,9 e 2,95 → 3,0). Relevante em torno da nota 3 (2,95 conta como nota 3,0 na condição das notas) e dos extremos do domínio (ex.: 9,95 arredonda para 10,0 e 0,04 para 0,0, ambas válidas). |
| Arredondamento da média (`HALF_UP`, uma casa) | Soma das notas arredondadas | A média é calculada sobre as notas já arredondadas. Como essas notas têm uma casa decimal, a média exata é a soma dividida por 3. A soma 8,8 leva a 2,93… → 2,9 e a soma 8,9 leva a 2,96… → 3,0; analogamente 14,8 → 4,9 e 14,9 → 5,0; 20,8 → 6,9 e 20,9 → 7,0. |
| Ambiguidade: domínio × arredondamento | Notas logo fora de [0, 10] | A especificação não diz se o domínio é verificado antes ou depois do arredondamento: uma nota como 10,04 (que arredondaria para 10,0) ou −0,04 (que arredondaria para 0,0) pode ser inválida ou aceita. Também não trata a representação binária de `Float` em valores com segunda casa 5. |

#### Tabela de decisão


| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| ACA-01 | Frequência < 75; média < 3; notas: indiferente | REMF |
| ACA-02 | Frequência < 75; 3 ≤ média < 5; notas: indiferente | REPF |
| ACA-03 | Frequência < 75; 5 ≤ média < 7; notas: indiferente | REPF |
| ACA-04 | Frequência < 75; média ≥ 7; notas: indiferente | REPF |
| ACA-05 | Frequência ≥ 75; média < 3; notas: indiferente | REP |
| ACA-06 | Frequência ≥ 75; 3 ≤ média < 5; notas: indiferente (inclusive todas ≥ 3) | REC |
| ACA-07 | Frequência ≥ 75; 5 ≤ média < 7; pelo menos uma nota < 3 | REC |
| ACA-08 | Frequência ≥ 75; 5 ≤ média < 7; todas as notas ≥ 3 | APRN |
| ACA-09 | Frequência ≥ 75; média ≥ 7; notas: indiferente (inclusive com alguma nota < 3) | APR |
| ACA-E1 | Uma das notas nula; demais argumentos válidos | `NullPointerException` |
| ACA-E2 | Frequência nula; notas válidas | `NullPointerException` |
| ACA-E3 | Uma das notas < 0 ou > 10; demais argumentos válidos | `IllegalArgumentException` |
| ACA-E4 | Uma das notas NaN, +infinito ou −infinito; demais argumentos válidos | `IllegalArgumentException` |
| ACA-E5 | Frequência < 0 ou > 100; notas válidas | `IllegalArgumentException` |

Todas as condições usam os valores arredondados. A condição sobre as notas só decide o resultado em ACA-07 e ACA-08; em ACA-09, uma nota abaixo de 3 compensada pelas demais não impede APR.

### Análise caixa-branca do grupo


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `consolidarParcialmente`, frequência nula | `Objects.requireNonNull(frequencia)` é a primeira verificação do método e lança `NullPointerException`. Como a frequência é verificada antes das notas, uma frequência nula dispara essa exceção mesmo que alguma nota também seja inválida. | Frequência nula (exceção) e não nula (segue para a validação do domínio). |
| `consolidarParcialmente`, domínio da frequência | `frequencia < 0 \|\| frequencia > 100` lança `IllegalArgumentException`. Por curto-circuito, `frequencia > 100` só é avaliada quando a frequência não é negativa. A validação ocorre antes de qualquer nota ser examinada, então uma frequência fora do domínio dispara `IllegalArgumentException` mesmo com nota nula. | Só a primeira condição verdadeira (frequência negativa), só a segunda verdadeira (acima de 100) e ambas falsas (segue para as notas), incluindo os extremos válidos 0 e 100. |
| `arredondarNota`, nota nula | `Objects.requireNonNull(nota)` lança `NullPointerException`. O método é chamado em sequência para `nota1`, `nota2` e `nota3`; a primeira nota inválida na ordem interrompe o método. | Nota nula e não nula em cada uma das três posições (`nota1`, `nota2`, `nota3`), com as notas anteriores válidas. |
| `arredondarNota`, domínio da nota | `!Float.isFinite(nota) \|\| nota < 0 \|\| nota > 10` lança `IllegalArgumentException`. Por curto-circuito, `nota < 0` só é avaliada para notas finitas e `nota > 10` só para notas finitas e não negativas; NaN e infinitos disparam já na primeira condição. A verificação ocorre antes do arredondamento, então uma nota como 10,04 é rejeitada mesmo que arredondasse para 10,0. | Cada condição verdadeira sozinha (não finita: NaN, +infinito e −infinito; negativa; acima de 10) e todas falsas (nota válida, incluindo 0 e 10), em cada uma das três posições. |
| `arredondarNota`, arredondamento | Caminho sem decisão: a nota é convertida com `new BigDecimal(nota.toString())` e arredondada para uma casa com `HALF_UP`. Partir do texto do `Float` evita que a representação binária desloque valores com segunda casa decimal 5. | Notas com segunda casa decimal abaixo de 5 e igual a 5, em especial em torno de 3 (condição da menor nota). |
| `consolidarParcialmente`, cálculo da média | Caminho sem decisão: a média é a soma das três notas já arredondadas dividida por 3, com uma casa e `HALF_UP`. | Somas de notas arredondadas que levam a média logo abaixo e exatamente sobre 3, 5 e 7 após o arredondamento. |
| `consolidarParcialmente`, média abaixo de 3 | `media < 3` é a primeira decisão de classificação. Quando verdadeira, a frequência é examinada pelo operador ternário; quando falsa, segue para a verificação da frequência mínima. | Verdadeiro (média < 3, incluindo média 2,9) e falso (média ≥ 3, incluindo média exatamente 3,0). |
| `consolidarParcialmente`, ternário REMF/REP | Avaliado só com média < 3: `frequencia < 75 ? REMF : REP`. | Os dois resultados: frequência < 75 (REMF) e ≥ 75 (REP), incluindo frequência 74 (REMF) e frequência 75 (REP). |
| `consolidarParcialmente`, frequência mínima | Avaliada só com média ≥ 3: `frequencia < 75` retorna REPF, qualquer que seja a média (inclusive ≥ 7) e as notas. | Verdadeiro (REPF, incluindo um caso com média ≥ 7) e falso (segue para a média de aprovação), incluindo frequência 74 (verdadeiro, REPF) e frequência 75 (falso). |
| `consolidarParcialmente`, média de aprovação | Avaliada só com média ≥ 3 e frequência ≥ 75: `media >= 7` retorna APR sem examinar a menor nota. | Verdadeiro (APR, incluindo um caso com alguma nota < 3) e falso (segue para a decisão de APRN), incluindo média 6,9 (falso) e média 7,0 (verdadeiro, APR). |
| `consolidarParcialmente`, aprovação por notas | Avaliada só com 3 ≤ média < 7 e frequência ≥ 75: `media >= 5 && menorNota >= 3` retorna APRN; caso contrário, o método retorna REC. Por curto-circuito, a menor nota só é avaliada quando a média é ≥ 5. | Decisão verdadeira (APRN) e, para cada condição, um caso em que só ela a torna falsa: média < 5 (REC, sem avaliar a menor nota) e média ≥ 5 com menor nota < 3 (REC). Incluir as fronteiras da média, 4,9 (REC) e 5,0 (APRN se todas as notas ≥ 3), e as da menor nota arredondada, 2,9 (REC) e 3,0 (APRN se média ≥ 5). |
