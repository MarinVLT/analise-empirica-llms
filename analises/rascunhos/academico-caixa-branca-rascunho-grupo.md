# Rascunho do grupo — caixa-branca do acadêmico

Rascunho elaborado pelo grupo em 01/12/2026 na forma de comentários sobre uma cópia do código de produção (`ConsolidacaoParcial.java`, sem o Javadoc). O código de produção não foi alterado. Em 01/12/2026, a formatação dos comentários (caixa alta, abreviações e posição) foi padronizada no estilo do rascunho do pôquer, sem alteração de conteúdo. A versão final da análise, completada com apoio de IA, está em `analises/academico.md`.

```java
package br.com.academico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ConsolidacaoParcial {
    public static SituacaoAcademica consolidarParcialmente(
            Float nota1, Float nota2, Float nota3, Integer frequencia) {
        Objects.requireNonNull(frequencia, "frequencia");
        // Verifica se a frequência de entrada é válida, ou seja, se está entre 0 e 100
        if (frequencia < 0 || frequencia > 100) {
            throw new IllegalArgumentException("Frequência deve estar entre 0 e 100");
        }

        BigDecimal primeira = arredondarNota(nota1);
        BigDecimal segunda = arredondarNota(nota2);
        BigDecimal terceira = arredondarNota(nota3);
        BigDecimal media = primeira.add(segunda).add(terceira)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);
        // Verifica se a média é maior ou igual a 3
        if (media.compareTo(BigDecimal.valueOf(3)) < 0) {
            // Verifica se a frequência é maior ou igual a 75, que é o limite
            // e que diferencia REMF de REP
            return frequencia < 75 ? SituacaoAcademica.REMF : SituacaoAcademica.REP;
        }
        // Verifica se a frequência é maior ou igual a 75, que é o limite
        if (frequencia < 75) {
            return SituacaoAcademica.REPF;
        }
        // Verifica se a média é maior ou igual a 7, o que já aprova direto
        if (media.compareTo(BigDecimal.valueOf(7)) >= 0) {
            return SituacaoAcademica.APR;
        }
        BigDecimal menorNota = primeira.min(segunda).min(terceira);
        // Verifica se a média é maior ou igual a 5 e se a menor nota das unidades é maior ou igual a 3
        if (media.compareTo(BigDecimal.valueOf(5)) >= 0 && menorNota.compareTo(BigDecimal.valueOf(3)) >= 0) {
            return SituacaoAcademica.APRN;
        }
        // Se não entrar em nenhuma das situações acima, o resultado é REC
        return SituacaoAcademica.REC;
    }

    private static BigDecimal arredondarNota(Float nota) {
        Objects.requireNonNull(nota, "nota");
        // Verifica se a nota de entrada está entre 0 e 10
        if (!Float.isFinite(nota) || nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota deve ser finita e estar entre 0 e 10");
        }
        return new BigDecimal(nota.toString()).setScale(1, RoundingMode.HALF_UP);
    }
}
```
