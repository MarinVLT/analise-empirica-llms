# Rascunho do grupo — caixa-branca do aluguel

Rascunho elaborado pelo grupo em 01/12/2026 na forma de comentários sobre uma cópia do código de produção (`CalculadoraCustoLocacao.java`). O código de produção não foi alterado. Em 01/12/2026, a formatação dos comentários (caixa alta, abreviações, erros de digitação e posição) foi padronizada no estilo do rascunho do pôquer, sem alteração de conteúdo. A versão final da análise, completada com apoio de IA, está em `analises/aluguel.md`.

```java
package br.com.aluguelcarros;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraCustoLocacao
{
    public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente, int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro, boolean possuiAtrasoAnterior)
    {
        // Verifica se alguma das entradas é nula; basta uma ser nula para entrar aqui
        // Casos que podem acontecer para entrar nessa condição (N = nulo; X = não nulo):
        // N X X
        // X N X
        // X X N
        // N N X
        // N X N
        // X N N
        // N N N
        if (categoria == null || nivelCliente == null || seguro == null)
        {
            throw new NullPointerException("Argumentos não podem ser nulos");
        }

        // Verifica se alguma das entradas é negativa ou igual a zero; basta uma ser para lançar a exceção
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

        // Categorias: ECONOMICO, INTERMEDIARIO e SUV (3 casos)
        // Apenas se a categoria for ECONOMICO entra neste if
        if (categoria == CategoriaVeiculo.ECONOMICO)
        {
            valorDiaria = new BigDecimal("120.00");
        }
        // Apenas se a categoria for INTERMEDIARIO
        else if (categoria == CategoriaVeiculo.INTERMEDIARIO)
        {
            valorDiaria = new BigDecimal("180.00");
        }
        // Se não for nenhuma dessas, pode ser qualquer categoria que não seja INTERMEDIARIO ou ECONOMICO
        else
        {
            valorDiaria = new BigDecimal("280.00");
        }

        BigDecimal taxaDescontoDuracao;
        // Só entra aqui se 1 <= número de diárias <= 2
        if (numeroDiarias <= 2)
        {
            taxaDescontoDuracao = BigDecimal.ZERO;
        }
        // Só entra aqui se 1 <= número de diárias <= 6
        // Porém, como a condição anterior cobre de 1 a 2, esta condição só roda a partir de 3
        else if (numeroDiarias <= 6)
        {
            taxaDescontoDuracao = new BigDecimal("0.05");
        }
        // Só entra aqui se 1 <= número de diárias <= 14
        // Porém, como as condições anteriores cobrem de 1 a 2 e de 1 a 6, esta condição só roda a partir de 7
        else if (numeroDiarias <= 14)
        {
            taxaDescontoDuracao = new BigDecimal("0.10");
        }
        // Se o número de diárias for maior ou igual a 15, entra aqui
        else
        {
            taxaDescontoDuracao = new BigDecimal("0.15");
        }

        BigDecimal valorBrutoDiarias = valorDiaria.multiply(BigDecimal.valueOf(numeroDiarias));
        BigDecimal descontoDuracao = valorBrutoDiarias.multiply(taxaDescontoDuracao);
        BigDecimal valorDiariasComDesconto = valorBrutoDiarias.subtract(descontoDuracao);

        // Cada condição representa um requisito independente para o benefício.
        BigDecimal taxaDescontoFidelidade;
        // Se possuir atraso, for cliente COMUM ou tiver menos de 5 diárias, já cai na última condição do bloco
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
        // Se o excedente for zero ou menor, entra aqui
        if (quilometrosExcedentes <= 0)
        {
            custoQuilometragem = BigDecimal.ZERO;
        }
        // Se não, é cobrado aqui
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
            // Excedente acima de 300 km é sempre cobrado a 1,50 a partir do primeiro km excedente
            else
            {
                tarifaQuilometrica = new BigDecimal("1.50");
            }
            custoQuilometragem = BigDecimal.valueOf(quilometrosExcedentes).multiply(tarifaQuilometrica);
        }

        BigDecimal valorSeguroDiaria;
        // SEM_SEGURO entra aqui
        if (seguro == TipoSeguro.SEM_SEGURO)
        {
            valorSeguroDiaria = BigDecimal.ZERO;
        }
        // BASICO entra aqui
        else if (seguro == TipoSeguro.BASICO)
        {
            valorSeguroDiaria = new BigDecimal("25.00");
        }
        // Qualquer outro entra aqui
        else
        {
            valorSeguroDiaria = new BigDecimal("45.00");
        }
        BigDecimal custoSeguro = valorSeguroDiaria.multiply(BigDecimal.valueOf(numeroDiarias));

        BigDecimal custoAtraso;
        // 1 hora ou menos entra aqui
        if (horasAtraso <= 1)
        {
            custoAtraso = BigDecimal.ZERO;
        }
        // 3 horas ou menos entra aqui
        else if (horasAtraso <= 3)
        {
            custoAtraso = valorDiaria.multiply(new BigDecimal("0.20")).multiply(BigDecimal.valueOf(horasAtraso));
        }
        // 4 horas ou mais entra aqui
        else
        {
            custoAtraso = valorDiaria;
        }

        BigDecimal total = valorFinalDiarias.add(custoQuilometragem).add(custoSeguro).add(custoAtraso);
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
```
