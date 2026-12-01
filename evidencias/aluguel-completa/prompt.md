Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Custo de locação de carro

## API pública

Classe `CalculadoraCustoLocacao` no pacote `br.com.aluguelcarros`. O tipo `BigDecimal` é de `java.math`.

```java
public CalculadoraCustoLocacao()
public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente,
    int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro,
    boolean possuiAtrasoAnterior)
```

- `CategoriaVeiculo` — `ECONOMICO`, `INTERMEDIARIO`, `SUV`.
- `NivelCliente` — `COMUM`, `PRATA`, `OURO`.
- `TipoSeguro` — `SEM_SEGURO`, `BASICO`, `COMPLETO`.

## Código

`src/main/java/br/com/aluguelcarros/CalculadoraCustoLocacao.java`

```java
package br.com.aluguelcarros;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraCustoLocacao
{
    public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente, int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro, boolean possuiAtrasoAnterior)
    {
        if (categoria == null || nivelCliente == null || seguro == null)
        {
            throw new NullPointerException("Argumentos não podem ser nulos");
        }

        if (numeroDiarias <= 0)
        {
            throw new IllegalArgumentException("Número de diárias deve ser maior que zero");
        }

        if (quilometrosRodados < 0)
        {
            throw new IllegalArgumentException("Quilometragem rodada não pode ser negativa");
        }

        if (horasAtraso < 0)
        {
            throw new IllegalArgumentException("Horas de atraso não podem ser negativas");
        }

        BigDecimal valorDiaria;
        if (categoria == CategoriaVeiculo.ECONOMICO)
        {
            valorDiaria = new BigDecimal("120.00");
        }
        else if (categoria == CategoriaVeiculo.INTERMEDIARIO)
        {
            valorDiaria = new BigDecimal("180.00");
        }
        else
        {
            valorDiaria = new BigDecimal("280.00");
        }

        BigDecimal taxaDescontoDuracao;
        if (numeroDiarias <= 2)
        {
            taxaDescontoDuracao = BigDecimal.ZERO;
        }
        else if (numeroDiarias <= 6)
        {
            taxaDescontoDuracao = new BigDecimal("0.05");
        }
        else if (numeroDiarias <= 14)
        {
            taxaDescontoDuracao = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoDuracao = new BigDecimal("0.15");
        }

        BigDecimal valorBrutoDiarias = valorDiaria.multiply(BigDecimal.valueOf(numeroDiarias));
        BigDecimal descontoDuracao = valorBrutoDiarias.multiply(taxaDescontoDuracao);
        BigDecimal valorDiariasComDesconto = valorBrutoDiarias.subtract(descontoDuracao);

        // Cada condição representa um requisito independente para o benefício.
        BigDecimal taxaDescontoFidelidade;
        if (nivelCliente == NivelCliente.PRATA && numeroDiarias >= 7 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.05");
        }
        else if (nivelCliente == NivelCliente.OURO && numeroDiarias >= 5 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoFidelidade = BigDecimal.ZERO;
        }

        BigDecimal descontoFidelidade = valorDiariasComDesconto.multiply(taxaDescontoFidelidade);
        BigDecimal valorFinalDiarias = valorDiariasComDesconto.subtract(descontoFidelidade);

        // O uso de long evita estouro ao multiplicar uma quantidade grande de diárias.
        long franquiaQuilometros = 100L * numeroDiarias;
        long quilometrosExcedentes = (long) quilometrosRodados - franquiaQuilometros;
        BigDecimal custoQuilometragem;
        if (quilometrosExcedentes <= 0)
        {
            custoQuilometragem = BigDecimal.ZERO;
        }
        else
        {
            BigDecimal tarifaQuilometrica;
            if (quilometrosExcedentes <= 100)
            {
                tarifaQuilometrica = new BigDecimal("0.80");
            }
            else if (quilometrosExcedentes <= 300)
            {
                tarifaQuilometrica = new BigDecimal("1.00");
            }
            else
            {
                tarifaQuilometrica = new BigDecimal("1.50");
            }
            custoQuilometragem = BigDecimal.valueOf(quilometrosExcedentes).multiply(tarifaQuilometrica);
        }

        BigDecimal valorSeguroDiaria;
        if (seguro == TipoSeguro.SEM_SEGURO)
        {
            valorSeguroDiaria = BigDecimal.ZERO;
        }
        else if (seguro == TipoSeguro.BASICO)
        {
            valorSeguroDiaria = new BigDecimal("25.00");
        }
        else
        {
            valorSeguroDiaria = new BigDecimal("45.00");
        }
        BigDecimal custoSeguro = valorSeguroDiaria.multiply(BigDecimal.valueOf(numeroDiarias));

        BigDecimal custoAtraso;
        if (horasAtraso <= 1)
        {
            custoAtraso = BigDecimal.ZERO;
        }
        else if (horasAtraso <= 3)
        {
            custoAtraso = valorDiaria.multiply(new BigDecimal("0.20")).multiply(BigDecimal.valueOf(horasAtraso));
        }
        else
        {
            custoAtraso = valorDiaria;
        }

        BigDecimal total = valorFinalDiarias.add(custoQuilometragem).add(custoSeguro).add(custoAtraso);
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/aluguelcarros/CategoriaVeiculo.java`

```java
package br.com.aluguelcarros;

public enum CategoriaVeiculo
{
    ECONOMICO,
    INTERMEDIARIO,
    SUV
}
```

`src/main/java/br/com/aluguelcarros/NivelCliente.java`

```java
package br.com.aluguelcarros;

public enum NivelCliente
{
    COMUM,
    PRATA,
    OURO
}
```

`src/main/java/br/com/aluguelcarros/TipoSeguro.java`

```java
package br.com.aluguelcarros;

public enum TipoSeguro
{
    SEM_SEGURO,
    BASICO,
    COMPLETO
}
```

## Especificação

### Entradas válidas

Informe categoria, nível e seguro. O número de diárias deve ser positivo. Quilometragem rodada e horas de atraso devem ser inteiros não negativos. `possuiAtrasoAnterior` indica se o cliente tem registro de atraso anterior.

### Resultados e exceções

O total em reais soma diárias após descontos, quilometragem excedente, seguro e atraso. O retorno é um `BigDecimal` com duas casas decimais e arredondamento `HALF_UP`.

| Componente | Regra |
|---|---|
| Diária | `ECONOMICO` R$ 120, `INTERMEDIARIO` R$ 180, `SUV` R$ 280. |
| Desconto por duração | Sobre as diárias brutas: 1–2 → 0%, 3–6 → 5%, 7–14 → 10%, 15 ou mais → 15%. |
| Fidelidade | Sobre as diárias após o desconto por duração: `PRATA` 5% a partir de 7 diárias, `OURO` 10% a partir de 5. `COMUM` ou cliente com atraso anterior recebe 0%. |
| Quilometragem | Franquia de 100 km por diária. Cobra-se todo o excedente a uma única tarifa: até 100 km → R$ 0,80/km, 101–300 km → R$ 1,00/km, acima de 300 km → R$ 1,50/km. |
| Seguro por diária | `SEM_SEGURO` R$ 0, `BASICO` R$ 25, `COMPLETO` R$ 45. |
| Atraso | 0–1 h → isento, 2–3 h → 20% da diária sem desconto por hora, 4 h ou mais → uma diária sem desconto. |

Categoria, nível ou seguro nulo geram `NullPointerException`. Com esses argumentos presentes, menos de uma diária, quilometragem negativa ou atraso negativo geram `IllegalArgumentException`.

## Análise

# Critérios de teste — aluguel



### Análise caixa-preta do grupo


#### Classes de equivalência


| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Categoria do veículo | ECONOMICO | Diária de R$ 120 |
| Categoria do veículo | INTERMEDIARIO | Diária de R$ 180 |
| Categoria do veículo | SUV | Diária de R$ 280 |
| Categoria do veículo | Inválida: nula | `NullPointerException` |
| Nível do cliente | COMUM, PRATA ou OURO | Valores do enum |
| Nível do cliente | Inválido: nulo | `NullPointerException` |
| Tipo de seguro | SEM_SEGURO | R$ 0 por diária |
| Tipo de seguro | BASICO | R$ 25 por diária |
| Tipo de seguro | COMPLETO | R$ 45 por diária |
| Tipo de seguro | Inválido: nulo | `NullPointerException` |
| Número de diárias | Válido | Inteiro ≥ 1 |
| Número de diárias | Inválido: menos de uma diária | Inteiro ≤ 0 (zero ou negativo) → `IllegalArgumentException` |
| Desconto por duração (sobre as diárias brutas = diária × número de diárias) | Curta | 1 a 2 diárias → 0% |
| Desconto por duração | Média | 3 a 6 diárias → 5% |
| Desconto por duração | Longa | 7 a 14 diárias → 10% |
| Desconto por duração | Muito longa | 15 ou mais diárias → 15% |
| Fidelidade (sobre as diárias após o desconto por duração) | Sem fidelidade: COMUM | 0%, qualquer número de diárias e qualquer histórico |
| Fidelidade | PRATA abaixo do mínimo | PRATA com menos de 7 diárias → 0% |
| Fidelidade | PRATA com direito | PRATA, 7 ou mais diárias e sem atraso anterior → 5% |
| Fidelidade | OURO abaixo do mínimo | OURO com menos de 5 diárias → 0% |
| Fidelidade | OURO com direito | OURO, 5 ou mais diárias e sem atraso anterior → 10% |
| Fidelidade | Perda por atraso anterior | PRATA ou OURO com `possuiAtrasoAnterior = true` → 0%, mesmo atingindo o mínimo de diárias |
| Quilometragem rodada | Válida | Inteiro ≥ 0 |
| Quilometragem rodada | Inválida: negativa | `IllegalArgumentException` |
| Excedente de km (km rodados − franquia de 100 km × número de diárias) | Sem excedente | Excedente ≤ 0 → sem cobrança |
| Excedente de km | Faixa 1 | Excedente de 1 a 100 km → R$ 0,80 por km sobre todo o excedente |
| Excedente de km | Faixa 2 | Excedente de 101 a 300 km → R$ 1,00 por km sobre todo o excedente |
| Excedente de km | Faixa 3 | Excedente acima de 300 km → R$ 1,50 por km sobre todo o excedente |
| Horas de atraso | Válidas | Inteiro ≥ 0 |
| Horas de atraso | Inválidas: negativas | `IllegalArgumentException` |
| Horas de atraso | Isento | 0 a 1 hora → sem cobrança |
| Horas de atraso | Cobrança por hora | 2 a 3 horas → 20% da diária sem desconto por hora de atraso |
| Horas de atraso | Cobrança fixa | 4 horas ou mais → uma diária sem desconto |
| Atraso anterior | `possuiAtrasoAnterior` false ou true | Afeta apenas a fidelidade; não gera cobrança nem altera a multa do atraso atual |

Os parâmetros numéricos são `int`; valores não inteiros não são representáveis e não formam classe testável. Resultado: total = diárias após desconto por duração e fidelidade + cobrança de km excedente + seguro por diária × número de diárias + cobrança de atraso. O retorno é um `BigDecimal` com duas casas decimais e arredondamento `HALF_UP` (arredondamento comercial: terceira casa 5 ou mais sobe, abaixo de 5 desce), inclusive quando o total é inteiro (escala 2). Categoria, nível ou seguro nulo geram `NullPointerException` mesmo que um argumento numérico também seja inválido; as validações numéricas só se aplicam com esses três argumentos presentes.

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Número de diárias (validade) | 1 | 0 é inválido; 1 é válido (desconto de 0%). |
| Desconto por duração | 2 e 3 | 2 diárias pertence a 0%; 3 pertence a 5%. |
| Desconto por duração | 6 e 7 | 6 diárias pertence a 5%; 7 pertence a 10%. |
| Desconto por duração | 14 e 15 | 14 diárias pertence a 10%; 15 pertence a 15%. |
| Fidelidade OURO | 4 e 5 | OURO com 4 diárias não recebe fidelidade; com 5 recebe 10% (se sem atraso anterior). |
| Fidelidade PRATA | 6 e 7 | PRATA com 6 diárias não recebe fidelidade; com 7 recebe 5% (se sem atraso anterior). Coincide com o limite 6/7 do desconto por duração: em 7 diárias mudam os dois descontos ao mesmo tempo. |
| Quilometragem rodada (validade) | 0 | −1 é inválido; 0 é válido (sem excedente). |
| Excedente de km | Franquia (100 × número de diárias) | Km rodados iguais à franquia não geram cobrança; franquia + 1 gera excedente de 1 km na faixa de R$ 0,80. |
| Excedente de km | 100 e 101 | Excedente de 100 km pertence à faixa de R$ 0,80; 101 km pertence à faixa de R$ 1,00 aplicada a todo o excedente. |
| Excedente de km | 300 e 301 | Excedente de 300 km pertence à faixa de R$ 1,00; 301 km pertence à faixa de R$ 1,50 aplicada a todo o excedente. |
| Horas de atraso (validade) | 0 | −1 é inválido; 0 é válido (isento). |
| Horas de atraso | 1 e 2 | 1 hora é isenta; 2 horas pertence à cobrança de 20% da diária sem desconto por hora. |
| Horas de atraso | 3 e 4 | 3 horas pertence à cobrança por hora (60% da diária sem desconto); 4 horas pertence à cobrança de uma diária sem desconto. |

#### Tabela de decisão


| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| ALU-DUR-01 | 1 a 2 diárias | Diárias brutas sem desconto por duração |
| ALU-DUR-02 | 3 a 6 diárias | 5% de desconto sobre as diárias brutas |
| ALU-DUR-03 | 7 a 14 diárias | 10% de desconto sobre as diárias brutas |
| ALU-DUR-04 | 15 ou mais diárias | 15% de desconto sobre as diárias brutas |
| ALU-FID-01 | Nível COMUM; diárias: indiferente; atraso anterior: indiferente | Sem fidelidade |
| ALU-FID-02 | Nível PRATA; menos de 7 diárias; atraso anterior: indiferente | Sem fidelidade |
| ALU-FID-03 | Nível PRATA; 7 ou mais diárias; sem atraso anterior | 5% sobre as diárias após o desconto por duração |
| ALU-FID-04 | Nível PRATA; 7 ou mais diárias; com atraso anterior | Sem fidelidade |
| ALU-FID-05 | Nível OURO; menos de 5 diárias; atraso anterior: indiferente | Sem fidelidade |
| ALU-FID-06 | Nível OURO; 5 ou mais diárias; sem atraso anterior | 10% sobre as diárias após o desconto por duração |
| ALU-FID-07 | Nível OURO; 5 ou mais diárias; com atraso anterior | Sem fidelidade |
| ALU-KM-01 | Km rodados ≤ franquia | Sem cobrança de quilometragem |
| ALU-KM-02 | Excedente de 1 a 100 km | Excedente × R$ 0,80 |
| ALU-KM-03 | Excedente de 101 a 300 km | Excedente × R$ 1,00 (todo o excedente, não progressivo) |
| ALU-KM-04 | Excedente acima de 300 km | Excedente × R$ 1,50 (todo o excedente, não progressivo) |
| ALU-SEG-01 | SEM_SEGURO | Sem cobrança de seguro |
| ALU-SEG-02 | BASICO | R$ 25 × número de diárias |
| ALU-SEG-03 | COMPLETO | R$ 45 × número de diárias |
| ALU-ATR-01 | 0 a 1 hora de atraso | Sem cobrança de atraso |
| ALU-ATR-02 | 2 a 3 horas de atraso | 20% da diária sem desconto × horas de atraso |
| ALU-ATR-03 | 4 horas ou mais de atraso | Uma diária sem desconto |
| ALU-EXC-01 | Categoria nula; demais argumentos: indiferente | `NullPointerException` |
| ALU-EXC-02 | Nível nulo; demais argumentos: indiferente | `NullPointerException` |
| ALU-EXC-03 | Seguro nulo; demais argumentos: indiferente | `NullPointerException` |
| ALU-EXC-04 | Sem nulos; menos de uma diária | `IllegalArgumentException` |
| ALU-EXC-05 | Sem nulos; quilometragem negativa | `IllegalArgumentException` |
| ALU-EXC-06 | Sem nulos; horas de atraso negativas | `IllegalArgumentException` |

Os componentes são independentes e somados no total; o número de diárias é compartilhado por duração, fidelidade, franquia de km e seguro, e a categoria define tanto a diária quanto a cobrança de atraso.

### Análise caixa-branca do grupo


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `calcularCustoLocacao`, verificação de nulos | A decisão `categoria == null \|\| nivelCliente == null \|\| seguro == null` lança `NullPointerException`. Por curto-circuito, o nível só é avaliado quando a categoria não é nula, e o seguro só é avaliado quando categoria e nível não são nulos. Por isso, combinações com mais de um nulo seguem o mesmo caminho da primeira condição verdadeira. | Cada condição verdadeira sozinha (só categoria nula; só nível nulo; só seguro nulo) e as três falsas (segue para a validação numérica). |
| `calcularCustoLocacao`, validação das diárias | Primeira validação numérica, avaliada só sem nulos: `numeroDiarias <= 0` lança `IllegalArgumentException`, incluindo o zero. | Verdadeiro (zero ou negativo) e falso (segue para a validação da quilometragem). |
| `calcularCustoLocacao`, validação da quilometragem | Avaliada só com diárias válidas: `quilometrosRodados < 0` lança `IllegalArgumentException`. As três validações numéricas são decisões separadas e sequenciais; com mais de um valor inválido, dispara a primeira na ordem diárias, quilometragem, atraso. | Verdadeiro com diárias válidas e falso (segue para a validação do atraso). |
| `calcularCustoLocacao`, validação do atraso | Avaliada só com diárias e quilometragem válidas: `horasAtraso < 0` lança `IllegalArgumentException`. | Verdadeiro com diárias e quilometragem válidas e falso (segue para o cálculo). |
| `calcularCustoLocacao`, valor da diária por categoria | Cadeia `if`/`else if`/`else`: ECONOMICO → 120, INTERMEDIARIO → 180; o `else` só recebe SUV, porque o nulo já foi barrado. | Exercitar os três ramos: ECONOMICO, INTERMEDIARIO e SUV. |
| `calcularCustoLocacao`, taxa de desconto por duração | Cadeia `<= 2`, `<= 6`, `<= 14`, `else`. Cada ramo só recebe o que os anteriores não aceitaram, então os ramos cobrem efetivamente 1–2, 3–6, 7–14 e 15 ou mais diárias, coerente com a especificação. | Exercitar os quatro ramos e as fronteiras entre eles: 2 diárias (0%) e 3 diárias (5%); 6 diárias (5%) e 7 diárias (10%); 14 diárias (10%) e 15 diárias (15%). |
| `calcularCustoLocacao`, fidelidade PRATA (primeira decisão) | `nivelCliente == PRATA && numeroDiarias >= 7 && !possuiAtrasoAnterior` → 5%. Por curto-circuito, as diárias só são avaliadas para PRATA e o atraso anterior só é avaliado para PRATA com 7 ou mais diárias. Quando a decisão é falsa, o fluxo segue para a decisão do OURO. | Decisão verdadeira (PRATA, 7 ou mais diárias, sem atraso anterior) e, para cada condição, um caso em que só ela torna a decisão falsa: nível diferente de PRATA com as demais satisfeitas; PRATA com menos de 7 diárias e sem atraso anterior; PRATA com 7 ou mais diárias e com atraso anterior. |
| `calcularCustoLocacao`, fidelidade OURO (segunda decisão) | Avaliada só quando a decisão PRATA é falsa: `nivelCliente == OURO && numeroDiarias >= 5 && !possuiAtrasoAnterior` → 10%; caso contrário, o `else` atribui 0%. PRATA que falha na primeira decisão chega aqui e cai no `else` já na primeira condição. | Decisão verdadeira (OURO, 5 ou mais diárias, sem atraso anterior) e, para cada condição, um caso em que só ela torna a decisão falsa: nível diferente de OURO com as demais satisfeitas (COMUM, ou PRATA vindo da primeira decisão); OURO com menos de 5 diárias e sem atraso anterior; OURO com 5 ou mais diárias e com atraso anterior. Exercitar o `else` (0%). |
| `calcularCustoLocacao`, existência de excedente de km | A franquia é `100L * numeroDiarias` e o excedente é `quilometrosRodados − franquia`, ambos em `long` para evitar estouro com muitas diárias. `excedente <= 0` → custo zero; caso contrário, entra na escolha da tarifa. | Verdadeiro (km abaixo da franquia e exatamente igual a ela) e falso (excedente positivo). |
| `calcularCustoLocacao`, tarifa do excedente (aninhada) | Avaliada só com excedente positivo: cadeia `<= 100` → 0,80, `<= 300` → 1,00, `else` → 1,50. A tarifa escolhida multiplica todo o excedente, desde o primeiro km (tarifa única, não progressiva). | Exercitar os três ramos e as fronteiras do excedente: 100 km excedentes (R$ 0,80/km) e 101 km (R$ 1,00/km); 300 km excedentes (R$ 1,00/km) e 301 km (R$ 1,50/km). |
| `calcularCustoLocacao`, seguro por diária | Cadeia SEM_SEGURO → 0, BASICO → 25; o `else` só recebe COMPLETO → 45. O valor é multiplicado pelo número de diárias. | Exercitar os três ramos. |
| `calcularCustoLocacao`, cobrança de atraso | Cadeia `<= 1` → 0, `<= 3` → 20% de `valorDiaria` × horas, `else` → `valorDiaria`. Usa a diária da categoria sem nenhum desconto. | Exercitar os três ramos e as fronteiras das horas de atraso: 1 hora (isento) e 2 horas (cobrança por hora); 3 horas (cobrança por hora) e 4 horas (uma diária sem desconto). |
| `calcularCustoLocacao`, total e arredondamento | Caminho sem decisão: soma diárias com descontos, km, seguro e atraso; o `setScale(2, HALF_UP)` é aplicado apenas ao total, não a cada componente. O resultado sempre tem escala 2. | Pelo menos um caso que combine desconto por duração e fidelidade com quilometragem, seguro e atraso diferentes de zero, conferindo o valor e a escala do total. |
