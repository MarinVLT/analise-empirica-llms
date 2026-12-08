package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    // Helper to create a hand
    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    @Nested
    @DisplayName("Validações de construtor")
    class ConstrutorValidacoes {

        @Test
        @DisplayName("Lista de valores nula lança NullPointerException")
        void valoresNula() {
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
        }

        @Test
        @DisplayName("Lista de naipes nula lança NullPointerException")
        void naipesNulo() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            assertThrows(NullPointerException.class, () -> new Mao(valores, null));
        }

        @Test
        @DisplayName("Elemento nulo em valores lança NullPointerException")
        void elementoNuloEmValores() {
            List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO); // AJUSTE: List.of não aceita null (ver registro.md)
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        @DisplayName("Elemento nulo em naipes lança NullPointerException")
        void elementoNuloEmNaipes() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS); // AJUSTE: List.of não aceita null (ver registro.md)
            assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
        }

        @Test
        @DisplayName("Tamanho diferente de 5 lança IllegalArgumentException (valores menor)")
        void tamanhoMenorValores() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        @DisplayName("Tamanho diferente de 5 lança IllegalArgumentException (naipes maior)")
        void tamanhoMaiorNaipes() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        @DisplayName("Listas de tamanhos diferentes lança IllegalArgumentException")
        void tamanhosDiferentes() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        @DisplayName("Cartas repetidas lança IllegalArgumentException")
        void cartasRepetidas() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
        }

        @Test
        @DisplayName("Cartas distintas com mesmo valor mas naipes diferentes são válidas")
        void mesmoValorDiferentesNaipes() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
            // Não lança exceção
            assertDoesNotThrow(() -> new Mao(valores, naipes));
        }
    }

    @Nested
    @DisplayName("Classificações de mão")
    class Classificacoes {

        @Test
        @DisplayName("Sequência real do mesmo naipe (10-J-Q-K-A)")
        void sequenciaRealMesmoNaipe() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA,
                    ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS,
                    Naipe.ESPADAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência do mesmo naipe (A-2-3-4-5)")
        void sequenciaMesmoNaipeAsBaixo() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                    ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = Collections.nCopies(5, Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência do mesmo naipe (9-10-J-Q-K)")
        void sequenciaMesmoNaipeSemAs() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE,
                    ValorCarta.DAMA, ValorCarta.REI);
            List<Naipe> naipes = Collections.nCopies(5, Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Quadra")
        void quadra() {
            List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI,
                    ValorCarta.REI, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS,
                    Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
        }

        @Test
        @DisplayName("Trinca e par")
        void trincaEPar() {
            List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.SEIS,
                    ValorCarta.DAMA, ValorCarta.DAMA);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS,
                    Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
        }

        @Test
        @DisplayName("Cinco do mesmo naipe sem sequência")
        void cincoMesmoNaipeSemSequencia() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.CINCO,
                    ValorCarta.SETE, ValorCarta.NOVE);
            List<Naipe> naipes = Collections.nCopies(5, Naipe.PAUS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência com naipes diferentes (A-2-3-4-5)")
        void sequenciaComNaipesMisturados() {
            List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                    ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS,
                    Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        @DisplayName("Trinca")
        void trinca() {
            List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE,
                    ValorCarta.DOIS, ValorCarta.CINCO);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS,
                    Naipe.OUROS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
        }

        @Test
        @DisplayName("Dois pares")
        void doisPares() {
            List<ValorCarta> valores = List.of(ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.SETE,
                    ValorCarta.SETE, ValorCarta.AS); // AJUSTE: SES inexistente (ver registro.md)
            // O enum não tem "SES", usar SETE
            valores = List.of(ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.SETE,
                    ValorCarta.SETE, ValorCarta.AS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS,
                    Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
        }

        @Test
        @DisplayName("Um par")
        void umPar() {
            List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.DEZ, ValorCarta.TRES,
                    ValorCarta.SEIS, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS,
                    Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
        }

        @Test
        @DisplayName("Carta alta")
        void cartaAlta() {
            List<ValorCarta> valores = List.of(ValorCarta.DOIS, ValorCarta.CINCO, ValorCarta.NOVE,
                    ValorCarta.VALETE, ValorCarta.REI); // AJUSTE: J inexistente (ver registro.md)
            // ValorCarta.J não existe, usar VALETE
            valores = List.of(ValorCarta.DOIS, ValorCarta.CINCO, ValorCarta.NOVE,
                    ValorCarta.VALETE, ValorCarta.REI);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS,
                    Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }

        @Test
        @DisplayName("Ordem das cartas não altera classificação")
        void ordemIndependente() {
            List<ValorCarta> valoresOriginal = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                    ValorCarta.QUATRO, ValorCarta.CINCO);
            List<Naipe> naipesOriginal = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS,
                    Naipe.COPAS);
            Mao maoOriginal = criarMao(valoresOriginal, naipesOriginal);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, maoOriginal.classificar());

            List<ValorCarta> valoresPermutado = List.of(ValorCarta.CINCO, ValorCarta.AS, ValorCarta.QUATRO,
                    ValorCarta.DOIS, ValorCarta.TRES);
            List<Naipe> naipesPermutado = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS,
                    Naipe.COPAS);
            Mao maoPermutado = criarMao(valoresPermutado, naipesPermutado);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, maoPermutado.classificar());
        }

        @Test
        @DisplayName("Passagem de rei para ás no meio não é sequência")
        void passagemReiAsNaoSequencia() {
            List<ValorCarta> valores = List.of(ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, // AJUSTE: J, QUEEN, KING inexistentes (ver registro.md)
                    ValorCarta.AS, ValorCarta.DOIS);
            // Ajustar nomes: VALETE, DAMA, REI, AS, DOIS
            valores = List.of(ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI,
                    ValorCarta.AS, ValorCarta.DOIS);
            List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS,
                    Naipe.COPAS);
            Mao mao = criarMao(valores, naipes);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }
    }
}