package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemEspecificacao {

    // Helper to build notas that after rounding give desired values
    private static Float f(float v) {
        return Float.valueOf(v);
    }

    @Nested
    @DisplayName("Validação de argumentos")
    class ArgumentValidation {

        @Test
        void frequenciaNulaDeveLancarNullPointerException() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(f(5f), f(5f), f(5f), null));
        }

        @Test
        void notaNulaDeveLancarNullPointerException() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(null, f(5f), f(5f), 80));
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(f(5f), null, f(5f), 80));
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(f(5f), f(5f), null, 80));
        }

        @Test
        void frequenciaForaDoDomínioDeveLancarIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(f(5f), f(5f), f(5f), -1));
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(f(5f), f(5f), f(5f), 101));
        }

        @Test
        void notaForaDoDomínioDeveLancarIllegalArgumentException() {
            // negativa
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, f(5f), f(5f), 80));
            // acima de 10
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, f(5f), f(5f), 80));
        }

        @Test
        void notaNãoFinitaDeveLancarIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, f(5f), f(5f), 80));
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, f(5f), f(5f), 80));
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.NEGATIVE_INFINITY, f(5f), f(5f), 80));
        }
    }

    @Nested
    @DisplayName("Classificação de acordo com média e frequência")
    class Classification {

        // ---------- ACA-01 ----------
        @Test
        void mediaMenorQue3FrequenciaAbaixo75DeveRetornarREMF() {
            // notas que dão média 2,9 (ex.: 2,8, 2,9, 3,0 -> arredondam 2,8,2,9,3,0 => média 2,9)
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(2.8f), f(2.9f), f(3.0f), 74);
            assertEquals(SituacaoAcademica.REMF, s);
        }

        // ---------- ACA-05 ----------
        @Test
        void mediaMenorQue3Frequencia75OuMaisDeveRetornarREP() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(2.8f), f(2.9f), f(3.0f), 75);
            assertEquals(SituacaoAcademica.REP, s);
        }

        // ---------- ACA-02 & ACA-03 & ACA-04 ----------
        @Test
        void frequenciaAbaixo75QualquerMediaMaiorOuIgual3DeveRetornarREPF() {
            // média 3,0
            SituacaoAcademica s1 = ConsolidacaoParcial.consolidarParcialmente(f(3f), f(3f), f(3f), 50);
            // média 5,0
            SituacaoAcademica s2 = ConsolidacaoParcial.consolidarParcialmente(f(5f), f(5f), f(5f), 0);
            // média 7,0
            SituacaoAcademica s3 = ConsolidacaoParcial.consolidarParcialmente(f(7f), f(7f), f(7f), 74);
            assertAll(
                    () -> assertEquals(SituacaoAcademica.REPF, s1),
                    () -> assertEquals(SituacaoAcademica.REPF, s2),
                    () -> assertEquals(SituacaoAcademica.REPF, s3)
            );
        }

        // ---------- ACA-06 ----------
        @Test
        void frequencia75OuMaisMediaEntre3E5DeveRetornarREC() {
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(3f), f(3f), f(4f), 80);
            assertEquals(SituacaoAcademica.REC, s);
        }

        // ---------- ACA-07 ----------
        @Test
        void mediaEntre5E7ComMenorNotaAbaixo3DeveRetornarREC() {
            // notas: 2,9 (arredonda 2,9), 5,0, 5,0 => média (2,9+5,0+5,0)/3 = 4,3 -> arredonda 4,3 (mas queremos média >=5)
            // need média >=5, so use 5,0,5,0,2,9 => soma 12,9 => média 4,3 -> not enough.
            // Use 5,0,5,0,5,0 with one note 2,95 (arredonda 3,0) would not be <3.
            // Better: 5,0,5,0,4,9 (arredonda 4,9) => menor nota 4,9 >=3, not good.
            // Use 5,0,5,0,2,94 (arredonda 2,9) => soma 12,9 => média 4,3 still <5.
            // Need soma >=15 (media 5). Use 5,0,5,0,5,0 but then menor nota 5 >=3.
            // To get menor nota <3 while media >=5, use two high notes and one just below 3 after rounding.
            // Example: 9,9 (arredonda 9,9), 9,9 (9,9), 2,94 (2,9) => soma 22,7 => media 7,566 -> 7,6 >=7 -> APR, not REC.
            // Instead use 6,0,6,0,2,94 => soma 14,9 => media 4,966 -> 5,0 after rounding, menor nota 2,9 <3 => REC.
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(6.0f), f(6.0f), f(2.94f), 80);
            assertEquals(SituacaoAcademica.REC, s);
        }

        // ---------- ACA-08 ----------
        @Test
        void mediaEntre5E7ComTodasNotasMaiorIgual3DeveRetornarAPRN() { // AJUSTE: ">=" no nome original do método (ver registro.md)
            // notas 5,0 5,0 5,0 -> media 5,0
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(5f), f(5f), f(5f), 90);
            assertEquals(SituacaoAcademica.APRN, s);
        }

        // ---------- ACA-09 ----------
        @Test
        void mediaMaiorIgual7ComFrequenciaMaiorIgual75DeveRetornarAPR() { // AJUSTE: ">=" no nome original do método (ver registro.md)
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(7f), f(7f), f(7f), 75);
            assertEquals(SituacaoAcademica.APR, s);
        }

        @Test
        void mediaMaiorIgual7MesmoComNotaAbaixo3DeveRetornarAPR() {
            // 7,0 7,0 2,94 (arredonda 2,9) => soma 16,9 => media 5,633 -> 5,6 (não >=7) -> need >=7
            // Use 9,0 9,0 2,94 => soma 20,94 => media 6,98 -> 7,0 after rounding, menor nota <3
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(9f), f(9f), f(2.94f), 80);
            assertEquals(SituacaoAcademica.APR, s);
        }

        // ---------- Fronteiras de média ----------
        @Test
        void mediaExatamente3ComFrequenciaAcima75DeveRetornarREC() {
            // notas 3,0 3,0 3,0 => media 3,0
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(3f), f(3f), f(3f), 80);
            assertEquals(SituacaoAcademica.REC, s);
        }

        @Test
        void mediaExatamente5ComTodasNotasMaiorIgual3DeveRetornarAPRN() { // AJUSTE: ">=" no nome original do método (ver registro.md)
            // notas 5,0 5,0 5,0
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(5f), f(5f), f(5f), 80);
            assertEquals(SituacaoAcademica.APRN, s);
        }

        @Test
        void mediaExatamente7DeveRetornarAPR() {
            // notas 7,0 7,0 7,0
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(7f), f(7f), f(7f), 80);
            assertEquals(SituacaoAcademica.APR, s);
        }

        // ---------- Fronteiras de nota arredondada ----------
        @Test
        void notaArredondadaComSegundaCasa5DeveSerArredondadaParaCima() {
            // 2,95 -> 3,0
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(2.95f), f(5f), f(5f), 80);
            // notas arredondadas: 3,0 5,0 5,0 => media 4,3 -> 4,3 (REC)
            assertEquals(SituacaoAcademica.REC, s);
        }

        @Test
        void notaArredondadaComSegundaCasa5Abaixo3DeveSerConsideradaMaiorIgual3() { // AJUSTE: ">=" no nome original do método (ver registro.md)
            // 2,94 -> 2,9 (abaixo de 3)
            SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(f(2.94f), f(5f), f(5f), 80);
            // notas arredondadas: 2,9 5,0 5,0 => media 4,3 -> REC
            assertEquals(SituacaoAcademica.REC, s);
        }
    }
}