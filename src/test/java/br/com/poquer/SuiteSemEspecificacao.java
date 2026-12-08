package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SuiteSemEspecificacao {

    /* ---------- Helper ---------- */
    private static Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    /* ---------- Constructor validation ---------- */
    @Nested
    @DisplayName("Construtor")
    class Construtor {

        @Test
        void listaValoresNulaDeveLancarNullPointerException() {
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
        }

        @Test
        void listaNaipesNulaDeveLancarNullPointerException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            assertThrows(NullPointerException.class, () -> new Mao(valores, null));
        }

        @Test
        void elementoValorNuloDeveLancarNullPointerException() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void elementoNaipeNuloDeveLancarNullPointerException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void tamanhoDiferenteDeCincoDeveLancarIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void tamanhosDiferentesEntreListasDeveLancarIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void cartasRepetidasDeveLancarIllegalArgumentException() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.PAUS, Naipe.ESPADAS, Naipe.OUROS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        void maoValidaNaoLancaExcecao() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            assertDoesNotThrow(() -> criarMao(valores, naipes));
        }
    }

    /* ---------- Classification ---------- */
    @Nested
    @DisplayName("Classificação")
    class Classificacao {

        /* Helper to build a hand */
        private Mao mao(ValorCarta[] v, Naipe[] n) {
            return criarMao(Arrays.asList(v), Arrays.asList(n));
        }

        @Test
        void sequenciaRealDoMesmoNaipe() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS},
                    new Naipe[]{Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, m.classificar());
        }

        @Test
        void sequenciaDoMesmoNaipeComAsBaixo() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO},
                    new Naipe[]{Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS});
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, m.classificar());
        }

        @Test
        void sequenciaDoMesmoNaipeSemAs() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA,
                            ValorCarta.REI},
                    new Naipe[]{Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS});
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, m.classificar());
        }

        @Test
        void quadra() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES,
                            ValorCarta.SEIS},
                    new Naipe[]{Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.QUADRA, m.classificar());
        }

        @Test
        void trincaEPar() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.SETE, ValorCarta.SETE, ValorCarta.SETE, ValorCarta.NOVE,
                            ValorCarta.NOVE},
                    new Naipe[]{Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, m.classificar());
        }

        @Test
        void cincoDoMesmoNaipeSemSequencia() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.CINCO,
                            ValorCarta.SEIS},
                    new Naipe[]{Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS});
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, m.classificar());
        }

        @Test
        void sequenciaComNaipesMisturados() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                            ValorCarta.CINCO},
                    new Naipe[]{Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.SEQUENCIA, m.classificar());
        }

        @Test
        void trinca() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.NOVE,
                            ValorCarta.DEZ},
                    new Naipe[]{Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.TRINCA, m.classificar());
        }

        @Test
        void doisPares() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.NOVE, ValorCarta.NOVE,
                            ValorCarta.REI},
                    new Naipe[]{Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.DOIS_PARES, m.classificar());
        }

        @Test
        void umPar() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.TRES, ValorCarta.QUATRO,
                            ValorCarta.AS},
                    new Naipe[]{Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.UM_PAR, m.classificar());
        }

        @Test
        void cartaAlta() {
            Mao m = mao(
                    new ValorCarta[]{ValorCarta.AS, ValorCarta.TRES, ValorCarta.CINCO, ValorCarta.NOVE,
                            ValorCarta.REI},
                    new Naipe[]{Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS});
            assertEquals(ClassificacaoMao.CARTA_ALTA, m.classificar());
        }

        @Test
        void ordemDiferenteMantemClassificacao() {
            Mao m1 = mao(
                    new ValorCarta[]{ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS},
                    new Naipe[]{Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS});
            Mao m2 = mao(
                    new ValorCarta[]{ValorCarta.AS, ValorCarta.DEZ, ValorCarta.REI, ValorCarta.DAMA, ValorCarta.VALETE},
                    new Naipe[]{Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS});
            assertEquals(m1.classificar(), m2.classificar());
        }
    }
}