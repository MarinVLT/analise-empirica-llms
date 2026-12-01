# Rascunho do grupo — caixa-branca do acadêmico

Rascunho elaborado pelo grupo em 01/12/2026 na forma de comentários sobre uma cópia do código de produção (`ConsolidacaoParcial.java`, sem o Javadoc). O código de produção não foi alterado. A versão final da análise, completada com apoio de IA, está em `analises/academico.md`.

```java
package br.com.academico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ConsolidacaoParcial {
    public static SituacaoAcademica consolidarParcialmente(
            Float nota1, Float nota2, Float nota3, Integer frequencia) {
        Objects.requireNonNull(frequencia, "frequencia");
        //VERIFICA AQUI SE A ENTRADA DE FREQUENCIA É VALIDA, SE ESTA DENTRO DE 0 E 100 
        if (frequencia < 0 || frequencia > 100) {
            throw new IllegalArgumentException("Frequência deve estar entre 0 e 100");
        }

        BigDecimal primeira = arredondarNota(nota1);
        BigDecimal segunda = arredondarNota(nota2);
        BigDecimal terceira = arredondarNota(nota3);
        BigDecimal media = primeira.add(segunda).add(terceira)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);
        //AQUI VERIFICA SE A MEDIA >= 3
        if (media.compareTo(BigDecimal.valueOf(3)) < 0) {
            //AQUI JA VERIFICA SE A FREQUENCIA >= 75, QUE É O LIMITE
            //E QUE DIFERENCIA ENTRE REMF E REP
            return frequencia < 75 ? SituacaoAcademica.REMF : SituacaoAcademica.REP;
        }
        //AQUI JA VERIFICA SE A FREQUENCIA >= 75, QUE É O LIMITE 
        if (frequencia < 75) {
            return SituacaoAcademica.REPF;
        }
        //AQUI VERIFICA SE A MEDIA >= 7 QUE JA APROVA DIRETO
        if (media.compareTo(BigDecimal.valueOf(7)) >= 0) {
            return SituacaoAcademica.APR;
        }
        BigDecimal menorNota = primeira.min(segunda).min(terceira);
        // AQUI VERIFICA SE A MEDIA >= 5 E SE A MENOR NOTA DAS UNIDADES É >= 3
        if (media.compareTo(BigDecimal.valueOf(5)) >= 0 && menorNota.compareTo(BigDecimal.valueOf(3)) >= 0) {
            return SituacaoAcademica.APRN;
        }
        // SE N ENTRAR EM NENHUMA DESSAS SITUAÇÕES O RESULTADO É REC
        return SituacaoAcademica.REC;
    }

    private static BigDecimal arredondarNota(Float nota) {
        Objects.requireNonNull(nota, "nota");
        // AQUI VERIFICA SE NOTA DE ENTRADA ESTA DENTRO DE 0 e 10
        if (!Float.isFinite(nota) || nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota deve ser finita e estar entre 0 e 10");
        }
        return new BigDecimal(nota.toString()).setScale(1, RoundingMode.HALF_UP);
    }
}
```
