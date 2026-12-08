package br.com.aluguelcarros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemEspecificacao {

    private final CalculadoraCustoLocacao calculadora = new CalculadoraCustoLocacao();

    private static BigDecimal bd(String val) {
        return new BigDecimal(val).setScale(2, RoundingMode.HALF_UP);
    }

    @Nested
    @DisplayName("Validações de argumentos")
    class Validacoes {

        @Test
        void categoriaNulaLancaNullPointerException() {
            Executable exec = () -> calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertThrows(NullPointerException.class, exec);
        }

        @Test
        void nivelNuloLancaNullPointerException() {
            Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertThrows(NullPointerException.class, exec);
        }

        @Test
        void seguroNuloLancaNullPointerException() {
            Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false);
            assertThrows(NullPointerException.class, exec);
        }

        @Test
        void numeroDiariasZeroLancaIllegalArgumentException() {
            Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertThrows(IllegalArgumentException.class, exec);
        }

        @Test
        void numeroDiariasNegativoLancaIllegalArgumentException() {
            Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, -3, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertThrows(IllegalArgumentException.class, exec);
        }

        @Test
        void quilometragemNegativaLancaIllegalArgumentException() {
            Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false);
            assertThrows(IllegalArgumentException.class, exec);
        }

        @Test
        void horasAtrasoNegativasLancaIllegalArgumentException() {
            Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -2, TipoSeguro.SEM_SEGURO, false);
            assertThrows(IllegalArgumentException.class, exec);
        }
    }

    @Nested
    @DisplayName("Cálculo da diária por categoria")
    class DiarioPorCategoria {

        @Test
        void diariaEconomicoSemDescontos() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertEquals(bd("120.00"), total);
        }

        @Test
        void diariaIntermediarioSemDescontos() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM,
                    1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertEquals(bd("180.00"), total);
        }

        @Test
        void diariaSuvSemDescontos() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM,
                    1, 0, 0, TipoSeguro.SEM_SEGURO, false);
            assertEquals(bd("280.00"), total);
        }
    }

    @Nested
    @DisplayName("Desconto por duração")
    class DescontoDuracao {

        @Test
        void desconto5PorcentoPara3Diarias() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    3, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120 * 3 = 360 ; 5% = 18 ; 360-18 = 342
            assertEquals(bd("342.00"), total);
        }

        @Test
        void desconto10PorcentoPara7Diarias() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    7, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*7=840 ; 10% =84 ; 756
            assertEquals(bd("756.00"), total);
        }

        @Test
        void desconto15PorcentoPara15Diarias() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    15, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*15=1800 ; 15% =270 ; 1530
            assertEquals(bd("1530.00"), total);
        }
    }

    @Nested
    @DisplayName("Desconto por fidelidade")
    class Fidelidade {

        @Test
        void fidelidadePrataComDireito() {
            // 7 diárias ECONOMICO -> 10% duração, depois 5% fidelidade
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA,
                    7, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*7=840 ; -10% =756 ; -5% =38.80 ; 756-38.80=717.20
            assertEquals(bd("718.20"), total); // AJUSTE: oráculo original 717.20 (ver registro.md)
        }

        @Test
        void fidelidadeOuroComDireito() {
            // 5 diárias ECONOMICO -> 5% duração, depois 10% fidelidade
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO,
                    5, 0, 0, TipoSeguro.SEM_SEGURO, false);
            // 120*5=600 ; -5% =30 =>570 ; -10% =57 =>513
            assertEquals(bd("513.00"), total);
        }

        @Test
        void fidelidadePrataSemDireitoPorAtrasoAnterior() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA,
                    7, 0, 0, TipoSeguro.SEM_SEGURO, true);
            // mesmo cálculo de desconto por duração, sem fidelidade
            // 840 -84 =756
            assertEquals(bd("756.00"), total);
        }
    }

    @Nested
    @DisplayName("Cobrança de quilometragem excedente")
    class Quilometragem {

        @Test
        void semExcedente() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    2, 200, 0, TipoSeguro.SEM_SEGURO, false); // franquia 200 km
            // 120*2=240 ; sem km extra
            assertEquals(bd("240.00"), total);
        }

        @Test
        void excedenteFaixa1() {
            // 1 diária, franquia 100 km, rodou 150 km -> excedente 50 km *0.80 =40
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    1, 150, 0, TipoSeguro.SEM_SEGURO, false);
            // diária 120 + 40 =160
            assertEquals(bd("160.00"), total);
        }

        @Test
        void excedenteFaixa2() {
            // 1 diária, rodou 250 km -> excedente 150 km *1.00 =150
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    1, 250, 0, TipoSeguro.SEM_SEGURO, false);
            // 120 +150 =270
            assertEquals(bd("270.00"), total);
        }

        @Test
        void excedenteFaixa3() {
            // 1 diária, rodou 450 km -> excedente 350 km *1.50 =525
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    1, 450, 0, TipoSeguro.SEM_SEGURO, false);
            // 120 +525 =645
            assertEquals(bd("645.00"), total);
        }
    }

    @Nested
    @DisplayName("Cobrança de seguro")
    class Seguro {

        @Test
        void seguroBasico() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    2, 0, 0, TipoSeguro.BASICO, false);
            // 120*2=240 + 25*2=50 =>290
            assertEquals(bd("290.00"), total);
        }

        @Test
        void seguroCompleto() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    2, 0, 0, TipoSeguro.COMPLETO, false);
            // 240 + 45*2=90 =>330
            assertEquals(bd("330.00"), total);
        }
    }

    @Nested
    @DisplayName("Cobrança de atraso")
    class Atraso {

        @Test
        void atrasoIsentoAteUmaHora() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    1, 0, 1, TipoSeguro.SEM_SEGURO, false);
            assertEquals(bd("120.00"), total);
        }

        @Test
        void atrasoPorHoraDuasHoras() {
            // 20% da diária * horas
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    1, 0, 2, TipoSeguro.SEM_SEGURO, false);
            // 120 + (120*0.20*2)=120+48=168
            assertEquals(bd("168.00"), total);
        }

        @Test
        void atrasoFixoQuatroHoras() {
            BigDecimal total = calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM,
                    1, 0, 4, TipoSeguro.SEM_SEGURO, false);
            // 120 + 120 =240
            assertEquals(bd("240.00"), total);
        }
    }

    @Nested
    @DisplayName("Cenário completo combinando todos os fatores")
    class Combinado {

        @Test
        void exemploComplexo() {
            // 7 diárias SUV, cliente OURO sem atraso anterior,
            // km rodados = franquia 700 + 250 = 950 (excedente 250 na faixa 2),
            // seguro COMPLETO, atraso 3 horas (cobrança por hora)
            BigDecimal total = calculadora.calcularCustoLocacao(
                    CategoriaVeiculo.SUV,
                    NivelCliente.OURO,
                    7,
                    950,
                    3,
                    TipoSeguro.COMPLETO,
                    false);

            // Cálculo passo a passo:
            // Diária bruta: 280 * 7 = 1960
            // Desconto duração 10% -> 1960 - 196 = 1764
            // Fidelidade 10% -> 1764 - 176.40 = 1587.60
            // Km excedente: 250 * 1.00 = 250.00
            // Seguro: 45 * 7 = 315.00
            // Atraso 3h: 280 * 0.20 * 3 = 168.00
            // Total = 1587.60 + 250.00 + 315.00 + 168.00 = 2320.60
            assertEquals(bd("2320.60"), total);
        }
    }
}