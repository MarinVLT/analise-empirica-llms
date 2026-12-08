package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    // ---------- validações de argumentos ----------
    @Nested
    @DisplayName("Validações de argumentos")
    class ArgumentValidation {

        @Test
        void frequenciaNulaDeveLancarNullPointerException() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
        }

        @Test
        void notaNulaDeveLancarNullPointerException() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
        }

        @Test
        void frequenciaForaDoDomínioDeveLancarIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1));
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101));
        }

        @Test
        void notaForaDoDomínioDeveLancarIllegalArgumentException() {
            // abaixo de 0
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80));
            // acima de 10
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5f, 5f, 80));
        }

        @Test
        void notaNãoFinitaDeveLancarIllegalArgumentException() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80));
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80));
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.NEGATIVE_INFINITY, 5f, 5f, 80));
        }
    }

    // ---------- casos de decisão ----------
    @Nested
    @DisplayName("Casos de decisão de situação acadêmica")
    class DecisionCases {

        // Helper to simplify calls
        private SituacaoAcademica consolidar(float n1, float n2, float n3, int freq) {
            return ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, freq);
        }

        // ACA-01: frequência <75 e média <3 → REMF
        @Test
        void remfQuandoFrequenciaBaixaEMediaMenorQueTres() {
            // notas 2.9, 2.9, 2.9 → média 2.9 (arredondada)
            assertEquals(SituacaoAcademica.REMF, consolidar(2.9f, 2.9f, 2.9f, 74));
        }

        // ACA-02/03/04: frequência <75 e média >=3 → REPF
        @Test
        void repfQuandoFrequenciaBaixaEMediaEntreTresESete() {
            // média 4.0
            assertEquals(SituacaoAcademica.REPF, consolidar(4f, 4f, 4f, 50));
            // média 6.5
            assertEquals(SituacaoAcademica.REPF, consolidar(6.5f, 6.5f, 6.5f, 0));
            // média 8.0
            assertEquals(SituacaoAcademica.REPF, consolidar(8f, 8f, 8f, 74));
        }

        // ACA-05: frequência >=75 e média <3 → REP
        @Test
        void repQuandoFrequenciaAltaEMediaMenorQueTres() {
            assertEquals(SituacaoAcademica.REP, consolidar(2.9f, 2.9f, 2.9f, 75));
        }

        // ACA-09: frequência >=75 e média >=7 → APR
        @Test
        void aprQuandoFrequenciaAltaEMediaSeteOuMais() {
            assertEquals(SituacaoAcademica.APR, consolidar(7f, 7f, 7f, 80));
            // nota abaixo de 3 não impede APR
            assertEquals(SituacaoAcademica.APR, consolidar(2.9f, 9f, 9f, 90));
        }

        // ACA-06: frequência >=75, 3 ≤ média <5 → REC
        @Test
        void recQuandoFrequenciaAltaEMediaEntreTresEQuatroPontoNove() {
            assertEquals(SituacaoAcademica.REC, consolidar(3f, 3f, 3f, 80)); // média 3.0
            assertEquals(SituacaoAcademica.REC, consolidar(4.9f, 4.9f, 4.9f, 100)); // média 4.9
        }

        // ACA-07: frequência >=75, 5 ≤ média <7, alguma nota <3 → REC
        @Test
        void recQuandoMediaEntreCincoESeisPontoNoveENotaMenorQueTres() {
            // notas 2.9, 6, 7 → notas arredondadas 2.9,6.0,7.0 → média (2.9+6+7)/3 = 5.3 → 5.3
            assertEquals(SituacaoAcademica.REC, consolidar(2.9f, 6f, 7f, 80));
        }

        // ACA-08: frequência >=75, 5 ≤ média <7, todas notas ≥3 → APRN
        @Test
        void aprnQuandoMediaEntreCincoESeisPontoNoveETodasNotasPeloMenosTres() {
            // notas 5,5,5 → média 5.0
            assertEquals(SituacaoAcademica.APRN, consolidar(5f, 5f, 5f, 75));
            // notas 3,6,6 → média (3+6+6)/3 = 5.0
            assertEquals(SituacaoAcademica.APRN, consolidar(3f, 6f, 6f, 99));
        }

        // Testes de fronteira de arredondamento de notas (2,95 → 3,0)
        @Test
        void arredondamentoDeNotaAproximaFronteiraDeTres() {
            // 2.95 arredonda para 3.0, portanto todas as notas >=3
            assertEquals(SituacaoAcademica.REC, consolidar(2.95f, 5f, 5f, 80)); // AJUSTE: oráculo original APRN (ver registro.md)
        }

        // Testes de fronteira de média (2,95+2,95+2,95 = 8,85 → média 2,95 → 3,0)
        @Test
        void mediaArredondadaFronteiraEntreMenorQueTresEIgualA3() {
            // Cada nota 2.95 → arredonda 3.0, média 3.0 → REPF (freq <75)
            assertEquals(SituacaoAcademica.REPF, consolidar(2.95f, 2.95f, 2.95f, 70));
        }

        // Média exatamente 5,0 (14,9 soma) → APRN se notas >=3
        @Test
        void mediaExatamenteCincoAprovacaoPorNotas() {
            // notas 4.9,5,5 → arredondam 4.9,5.0,5.0 → soma 14.9 → média 5.0
            assertEquals(SituacaoAcademica.APRN, consolidar(4.9f, 5f, 5f, 80));
        }

        // Média exatamente 7,0 (20,9 soma) → APR
        @Test
        void mediaExatamenteSeteAprovado() {
            // notas 6.9,7,7 → arredondam 6.9,7.0,7.0 → soma 20.9 → média 7.0
            assertEquals(SituacaoAcademica.APR, consolidar(6.9f, 7f, 7f, 85));
        }
    }
}