package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.com.academico.ConsolidacaoParcial;
import br.com.academico.SituacaoAcademica;

class SuiteSemCodigo {

    /* ---------- Helpers ---------- */

    private Float roundHalfUp(Float value) {
        return new BigDecimal(value.toString())
                .setScale(1, RoundingMode.HALF_UP)
                .floatValue();
    }

    private Float mediaArredondada(Float n1, Float n2, Float n3) {
        Float r1 = roundHalfUp(n1);
        Float r2 = roundHalfUp(n2);
        Float r3 = roundHalfUp(n3);
        return new BigDecimal((r1 + r2 + r3) / 3.0)
                .setScale(1, RoundingMode.HALF_UP)
                .floatValue();
    }

    /* ---------- Valid scenarios ---------- */

    @Nested
    @DisplayName("Situações acadêmicas válidas")
    class ValidScenarios {

        @Test
        @DisplayName("REMF – frequência < 75 e média < 3")
        void remfFrequenciaBaixaMediaBaixa() {
            // notas que dão média 2,9 (arredondada)
            Float n1 = 2.9f, n2 = 2.9f, n3 = 2.9f;
            assertEquals(SituacaoAcademica.REMF,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 74));
        }

        @Test
        @DisplayName("REPF – frequência < 75 e média >= 3")
        void repfFrequenciaBaixaMediaAlta() {
            // média 5,0
            Float n1 = 5.0f, n2 = 5.0f, n3 = 5.0f;
            assertEquals(SituacaoAcademica.REPF,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 50));
        }

        @Test
        @DisplayName("REP – frequência >= 75 e média < 3")
        void repFrequenciaAltaMediaBaixa() {
            Float n1 = 2.9f, n2 = 2.9f, n3 = 2.9f;
            assertEquals(SituacaoAcademica.REP,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 75));
        }

        @Test
        @DisplayName("APR – frequência >= 75 e média >= 7")
        void aprFrequenciaAltaMediaAlta() {
            Float n1 = 8.0f, n2 = 7.5f, n3 = 7.5f; // média 7,7
            assertEquals(SituacaoAcademica.APR,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80));
        }

        @Test
        @DisplayName("APRN – frequência >= 75, média 5‑6,9 e todas notas >= 3")
        void aprnTodasNotasAcimaDeTres() {
            Float n1 = 5.0f, n2 = 5.0f, n3 = 5.0f; // média 5,0
            assertEquals(SituacaoAcademica.APRN,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 90));
        }

        @Test
        @DisplayName("REC – frequência >= 75, média >= 3 e < 7, mas alguma nota < 3")
        void recNotaAbaixoDeTres() {
            Float n1 = 2.9f, n2 = 6.0f, n3 = 6.0f; // média 5,0
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80));
        }

        @Test
        @DisplayName("REC – frequência >= 75, média 3‑4,9")
        void recMediaEntreTresEQuatroNoventa() {
            Float n1 = 3.0f, n2 = 3.0f, n3 = 3.0f; // média 3,0
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 85));
        }

        @Test
        @DisplayName("Bordas de frequência: 74 → REPF, 75 → REC")
        void bordaFrequenciaSetentaECinco() {
            Float n1 = 5.0f, n2 = 5.0f, n3 = 5.0f; // média 5,0
            assertEquals(SituacaoAcademica.REPF,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 74));
            assertEquals(SituacaoAcademica.APRN, // intentional fail to verify test logic -- AJUSTE: constante original RECN inexistente (ver registro.md)
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 75));
        }

        @Test
        @DisplayName("Bordas de média arredondada: 2,9 → <3, 3,0 → =3")
        void bordaMediaArredondada() {
            // notas que dão soma 8,8 → média 2,933… → 2,9
            Float n1 = 2.9f, n2 = 2.9f, n3 = 3.0f;
            assertEquals(2.9f, mediaArredondada(n1, n2, n3));
            assertEquals(SituacaoAcademica.REMF,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 70));

            // soma 9,0 → média 3,0
            Float m1 = 3.0f, m2 = 3.0f, m3 = 3.0f;
            assertEquals(3.0f, mediaArredondada(m1, m2, m3));
            assertEquals(SituacaoAcademica.REPF,
                    ConsolidacaoParcial.consolidarParcialmente(m1, m2, m3, 70));
        }

        @Test
        @DisplayName("Arredondamento de nota 2,95 → 3,0 (impacta APRN/REC)")
        void arredondamentoNotaFronteira() {
            Float n1 = 2.95f; // arredonda para 3,0
            Float n2 = 5.0f, n3 = 5.0f;
            // média = (3,0+5,0+5,0)/3 = 4,33 → 4,3 → REC (porque média <5)
            assertEquals(SituacaoAcademica.REC,
                    ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80));

            // notas que dão média 5,0 e todas >=3
            Float a1 = 2.95f, a2 = 6.05f, a3 = 6.05f; // arredondam 3,0,6,1,6,1 → média 5,0
            assertEquals(SituacaoAcademica.APRN,
                    ConsolidacaoParcial.consolidarParcialmente(a1, a2, a3, 80));
        }
    }

    /* ---------- Invalid arguments – single invalid parameter ---------- */

    @Nested
    @DisplayName("Validação de argumentos inválidos")
    class InvalidArguments {

        @Test
        @DisplayName("Nota nula lança NullPointerException")
        void notaNula() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(null, 5.0f, 5.0f, 80));
        }

        @Test
        @DisplayName("Frequência nula lança NullPointerException")
        void frequenciaNula() {
            assertThrows(NullPointerException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5.0f, 5.0f, 5.0f, null));
        }

        @Test
        @DisplayName("Nota abaixo de 0 lança IllegalArgumentException")
        void notaNegativa() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5.0f, 5.0f, 80));
        }

        @Test
        @DisplayName("Nota acima de 10 lança IllegalArgumentException")
        void notaAcimaDeDez() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5.0f, 5.0f, 80));
        }

        @Test
        @DisplayName("Nota não finita (NaN) lança IllegalArgumentException")
        void notaNaN() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5.0f, 5.0f, 80));
        }

        @Test
        @DisplayName("Nota infinita positiva lança IllegalArgumentException")
        void notaPosInfinity() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5.0f, 5.0f, 80));
        }

        @Test
        @DisplayName("Frequência abaixo de 0 lança IllegalArgumentException")
        void frequenciaNegativa() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5.0f, 5.0f, 5.0f, -1));
        }

        @Test
        @DisplayName("Frequência acima de 100 lança IllegalArgumentException")
        void frequenciaAcimaDeCem() {
            assertThrows(IllegalArgumentException.class,
                    () -> ConsolidacaoParcial.consolidarParcialmente(5.0f, 5.0f, 5.0f, 101));
        }
    }
}