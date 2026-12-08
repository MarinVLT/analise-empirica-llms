package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    /* ---------- Validação de parâmetros ---------- */

    @Test
    @DisplayName("NPE quando lista de valores é nula")
    void deveLancarNPE_ListaValoresNula() {
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
    }

    @Test
    @DisplayName("NPE quando lista de naipes é nula")
    void deveLancarNPE_ListaNaipesNula() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        assertThrows(NullPointerException.class, () -> new Mao(valores, null));
    }

    @Test
    @DisplayName("NPE quando algum elemento de valores é nulo")
    void deveLancarNPE_ElementoValorNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("NPE quando algum elemento de naipes é nulo")
    void deveLancarNPE_ElementoNaipeNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("IllegalArgumentException quando tamanho das listas é diferente de 5")
    void deveLancarIAE_TamanhoInvalido() {
        List<ValorCarta> quatro = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> quatroNaipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(quatro, quatroNaipes));

        List<ValorCarta> seis = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO, ValorCarta.SEIS);
        List<Naipe> seisNaipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS,
                Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(seis, seisNaipes));
    }

    @Test
    @DisplayName("IllegalArgumentException quando listas têm tamanhos diferentes")
    void deveLancarIAE_TamanhosDiferentes() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("IllegalArgumentException quando há carta repetida")
    void deveLancarIAE_CartaRepetida() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    /* ---------- Classificações válidas ---------- */

    @Nested
    @DisplayName("Classificações de sequência")
    class Sequencias {

        @Test
        @DisplayName("Sequência real do mesmo naipe (10-J-Q-K-A)")
        void sequenciaRealMesmoNaipe() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI,
                    ValorCarta.AS);
            List<Naipe> n = Arrays.asList(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência do mesmo naipe (A-2-3-4-5)")
        void sequenciaMesmoNaipeAsBaixo() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                    ValorCarta.CINCO);
            List<Naipe> n = Collections.nCopies(5, Naipe.PAUS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência do mesmo naipe (9-10-J-Q-K)")
        void sequenciaMesmoNaipeSemAs() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA,
                    ValorCarta.REI);
            List<Naipe> n = Collections.nCopies(5, Naipe.ESPADAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
        }

        @Test
        @DisplayName("Sequência misturando naipes")
        void sequenciaDiversosNaipes() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.OITO, ValorCarta.NOVE,
                    ValorCarta.DEZ);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        @DisplayName("Sequência alta com ás (10-J-Q-K-A) com naipes diferentes")
        void sequenciaAltaComAsDiversosNaipes() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.AS, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA,
                    ValorCarta.REI);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
        }

        @Test
        @DisplayName("Não é sequência quando há quebra rei‑ás no meio")
        void naoSequenciaQuebraReiAs() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS, ValorCarta.DOIS); // AJUSTE: J, Q, K inexistentes (ver registro.md)
            List<Naipe> n = Collections.nCopies(5, Naipe.COPAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }
    }

    @Nested
    @DisplayName("Classificações de combinações de valores")
    class Combincacoes {

        @Test
        @DisplayName("Quadra")
        void quadra() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI,
                    ValorCarta.AS);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
        }

        @Test
        @DisplayName("Trinca e par")
        void trincaEPar() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.SEIS,
                    ValorCarta.SEIS);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
        }

        @Test
        @DisplayName("Trinca")
        void trinca() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.DOIS,
                    ValorCarta.CINCO);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
        }

        @Test
        @DisplayName("Dois pares")
        void doisPares() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.TRES, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.SEIS,
                    ValorCarta.AS);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
        }

        @Test
        @DisplayName("Um par")
        void umPar() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.SETE, ValorCarta.NOVE, // AJUSTE: SETA inexistente (ver registro.md)
                    ValorCarta.REI);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
        }

        @Test
        @DisplayName("Carta alta")
        void cartaAlta() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.AS, ValorCarta.TRES, ValorCarta.CINCO, ValorCarta.SETE,
                    ValorCarta.NOVE);
            List<Naipe> n = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
        }
    }

    @Nested
    @DisplayName("Classificações de flush")
    class Flush {

        @Test
        @DisplayName("Cinco do mesmo naipe sem sequência")
        void cincoMesmoNaipeSemSequencia() {
            List<ValorCarta> v = Arrays.asList(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE,
                    ValorCarta.REI);
            List<Naipe> n = Collections.nCopies(5, Naipe.PAUS);
            Mao mao = criarMao(v, n);
            assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
        }
    }

    @Test
    @DisplayName("Mesma classificação independentemente da ordem das cartas")
    void ordemDasCartasNaoAfetaClassificacao() {
        List<ValorCarta> v1 = Arrays.asList(ValorCarta.DOIS, ValorCarta.DOIS, ValorCarta.CINCO, ValorCarta.CINCO,
                ValorCarta.AS);
        List<Naipe> n1 = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao1 = criarMao(v1, n1);
        ClassificacaoMao esperado = mao1.classificar();

        List<ValorCarta> v2 = Arrays.asList(ValorCarta.AS, ValorCarta.CINCO, ValorCarta.DOIS, ValorCarta.CINCO,
                ValorCarta.DOIS);
        List<Naipe> n2 = Arrays.asList(Naipe.COPAS, Naipe.ESPADAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS);
        Mao mao2 = criarMao(v2, n2);
        assertEquals(esperado, mao2.classificar());
    }
}