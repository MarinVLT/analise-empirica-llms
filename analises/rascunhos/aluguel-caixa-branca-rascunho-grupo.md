# Rascunho do grupo — caixa-branca do aluguel

Rascunho elaborado pelo grupo em 01/12/2026 na forma de comentários sobre uma cópia do código de produção (`CalculadoraCustoLocacao.java`). O código de produção não foi alterado. A versão final da análise, completada com apoio de IA, está em `analises/aluguel.md`.

```java
package br.com.aluguelcarros;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraCustoLocacao
{
    public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente, int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro, boolean possuiAtrasoAnterior)
    {

        //ESSE BLOCO VERIFICA ALGUMAS DAS ENTRADAS É NULA
        //PARA ENTRAR AQUI BASTA UMA SER NULA
        //OS CASOS QUE PODEM ACONTECER PARA ENTRAR NESSA CONDIÇÃO (N = NULL; X = NÃO NULO)
        //N X X
        //X N X
        //X X N
        //N N X
        //N X N
        //X N N
        //N N N
        if (categoria == null || nivelCliente == null || seguro == null)
        {
            throw new NullPointerException("Argumentos não podem ser nulos");
        } 

        //ESSE BLOCO VERIFICA SE ALGUMAS DAS ENTRADAS É NEGATIVA OU IGUAL A ZERO, BASTA UMA SER PARA ENTRAR NA 
        //EXCEPTION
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
        
        //CATEGORIA: ECONOMICO, INTERMEDIARIO, SUV.
        // 3 CASOS, APENAS SE CATEGORIA FOR ECONOMICO ENTRA NESSE IF 
        if (categoria == CategoriaVeiculo.ECONOMICO)
        {
            valorDiaria = new BigDecimal("120.00");
        }
        else if (categoria == CategoriaVeiculo.INTERMEDIARIO)
        {
            //APENAS SE FOR INTERMEDIARIO
            valorDiaria = new BigDecimal("180.00");
        }
        else
        {
            //SE N FOR NENHUM DESSES, LOGO PODE SER QUALQUER CATEGORIA SEM SER INTERMEDIARIO OU ECONOMICO
            valorDiaria = new BigDecimal("280.00");
        }

        BigDecimal taxaDescontoDuracao;
        //NUMEROS DE DIARIAS SO ENTRA AQUI SE N <= 2 && N >= 1
        if (numeroDiarias <= 2)
        {
            taxaDescontoDuracao = BigDecimal.ZERO;
        }
        //NUMEROS DE DIARIAS SO ENTRA AQUI SE N <= 6 && N >= 1
        //PODEREM COMO A CONDIÇÃO ANTERIOR COBRE 1 A 2, APENAS A PARTIR DE 3 QUE É ESSA CONDIÇÃO RODA
        else if (numeroDiarias <= 6)
        {
            taxaDescontoDuracao = new BigDecimal("0.05");
        }
        //NUMEROS DE DIARIAS SO ENTRA AQUI SE N <= 14 && N >= 1
        //PODEREM COMO A CONDIÇÃO ANTERIOR COBRE 1 A 2, E A OUTRA DE 1 A 6 APENAS A PARTIR DE 7 QUE É ESSA CONDIÇÃO RODA
        else if (numeroDiarias <= 14)
        {
            taxaDescontoDuracao = new BigDecimal("0.10");
        }
        else
                //SE N >= 15 ENTRA AQUI
        {
            taxaDescontoDuracao = new BigDecimal("0.15");
        }

        BigDecimal valorBrutoDiarias = valorDiaria.multiply(BigDecimal.valueOf(numeroDiarias));
        BigDecimal descontoDuracao = valorBrutoDiarias.multiply(taxaDescontoDuracao);
        BigDecimal valorDiariasComDesconto = valorBrutoDiarias.subtract(descontoDuracao);

        // Cada condição representa um requisito independente para o benefício.
        BigDecimal taxaDescontoFidelidade;
        //SE POSSUIR ATRASO, CLIENTE COMUM, DIARIA < 5 JA CAI NA ULTIMA CONDIÇÃO DO BLOCO
        // 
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
        //SE ZERO OU MENOR ENTRA
        if (quilometrosExcedentes <= 0)
        {
            custoQuilometragem = BigDecimal.ZERO;
        }
        else
        {
            //SE NÃO É COBRADO AQUI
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
                //KM EXC > 300KM É SEMPRE COBRADO 1.5 EM CIMA DO 1 KM EXCEDENTE
                tarifaQuilometrica = new BigDecimal("1.50");
            }
            custoQuilometragem = BigDecimal.valueOf(quilometrosExcedentes).multiply(tarifaQuilometrica);
        }

        BigDecimal valorSeguroDiaria;
        // SEM SEGURO ENTRA AQUI
        if (seguro == TipoSeguro.SEM_SEGURO)
        {
            valorSeguroDiaria = BigDecimal.ZERO;
        }
        //BASICO ENTRA AQUI
        else if (seguro == TipoSeguro.BASICO)
        {
            valorSeguroDiaria = new BigDecimal("25.00");
        }
        //QUALQUER OUTRO AQUI
        else
        {
            valorSeguroDiaria = new BigDecimal("45.00");
        }
        BigDecimal custoSeguro = valorSeguroDiaria.multiply(BigDecimal.valueOf(numeroDiarias));

        BigDecimal custoAtraso;
        //1 OU MENOS ENTRA AQUI 
        if (horasAtraso <= 1)
        {
            custoAtraso = BigDecimal.ZERO;
        }// 3 OU MENOS ENTRA AQUI
        else if (horasAtraso <= 3)
        {
            custoAtraso = valorDiaria.multiply(new BigDecimal("0.20")).multiply(BigDecimal.valueOf(horasAtraso));
        }
        else
        //4 OU MAIS AQUI
        {
            custoAtraso = valorDiaria;
        }

        BigDecimal total = valorFinalDiarias.add(custoQuilometragem).add(custoSeguro).add(custoAtraso);
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
```
