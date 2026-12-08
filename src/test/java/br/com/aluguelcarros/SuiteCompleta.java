package br.com.aluguelcarros;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    private CalculadoraCustoLocacao calc;

    @BeforeEach
    void setUp() {
        calc = new CalculadoraCustoLocacao();
    }

    // ---------- Exceções de nulidade ----------
    @Test
    void deveLancarNPEQuandoCategoriaNula() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarNPEQuandoNivelNulo() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarNPEQuandoSeguroNulo() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false));
    }

    // ---------- Exceções de argumentos numéricos ----------
    @Test
    void deveLancarIAEQuandoNumeroDiariasZero() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarIAEQuandoQuilometrosNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0,
                        TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void deveLancarIAEQuandoHorasAtrasoNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5,
                        TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- Cobrança de diária por categoria ----------
    @Test
    void calculaValorDiariaEconomicoSemDescontos() {
        BigDecimal esperado = new BigDecimal("120.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void calculaValorDiariaIntermediarioSemDescontos() {
        BigDecimal esperado = new BigDecimal("180.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void calculaValorDiariaSUVSemDescontos() {
        BigDecimal esperado = new BigDecimal("280.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- Desconto por duração ----------
    @Test
    void descontoDuracaoZeroPara2Diarias() {
        // 2 diárias ECONOMICO = 240, sem desconto
        BigDecimal esperado = new BigDecimal("240.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void descontoDuracaoCincoPorcentoPara3Diarias() {
        // 3 * 120 = 360; 5% = 18; total = 342
        BigDecimal esperado = new BigDecimal("342.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void descontoDuracaoDezPorcentoPara7Diarias() {
        // 7 * 120 = 840; 10% = 84; total = 756
        BigDecimal esperado = new BigDecimal("756.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 7,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void descontoDuracaoQuinzePorcentoPara15Diarias() {
        // 15 * 120 = 1800; 15% = 270; total = 1530
        BigDecimal esperado = new BigDecimal("1530.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 15,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- Fidelidade ----------
    @Test
    void fidelidadePrataComDireito() {
        // 7 diárias ECONOMICO = 840; 10% duracao = 84 -> 756
        // fidelidade 5% sobre 756 = 37.80 -> 718.20
        BigDecimal esperado = new BigDecimal("718.20");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void fidelidadePrataSemDireitoPorDiariasInsuficientes() {
        // 6 diárias, desconto 5% (360*0.05=18) => 342, sem fidelidade
        BigDecimal esperado = new BigDecimal("684.00"); // AJUSTE: oráculo original 342.00 (ver registro.md)
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 6,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void fidelidadePrataPerdePorAtrasoAnterior() {
        // 7 diárias, desconto duracao 10% => 756, mas sem fidelidade
        BigDecimal esperado = new BigDecimal("756.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7,
                0, 0, TipoSeguro.SEM_SEGURO, true));
    }

    @Test
    void fidelidadeOuroComDireito() {
        // 5 diárias SUV = 1400; desconto duracao 0% (<=2? no, 5 -> 5%? actually 5 diárias => 5% discount)
        // 5*280=1400; 5% =70 => 1330; fidelidade 10% => 133
        // total = 1197
        BigDecimal esperado = new BigDecimal("1197.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO, 5,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void fidelidadeOuroSemDireitoPorDiariasInsuficientes() {
        // 4 diárias INTERMEDIARIO = 720; desconto duracao 0% (<=2? no, 4 => 5%)
        // 4*180=720; 5% =36 => 684; no fidelidade
        BigDecimal esperado = new BigDecimal("684.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 4,
                0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void fidelidadeOuroPerdePorAtrasoAnterior() {
        // 5 diárias ECONOMICO = 600; 5% duracao =30 =>570; sem fidelidade
        BigDecimal esperado = new BigDecimal("570.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 5,
                0, 0, TipoSeguro.SEM_SEGURO, true));
    }

    // ---------- Quilometragem ----------
    @Test
    void quilometragemSemExcedente() {
        // 2 diárias, franquia 200 km, km rodados 200
        BigDecimal esperado = new BigDecimal("240.00"); // 2*120
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2,
                200, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void quilometragemExcedenteFaixaUm() {
        // 1 diária, franquia 100, km rodados 150 => excedente 50 *0.80 =40
        // diária 120 => total 160
        BigDecimal esperado = new BigDecimal("160.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                150, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void quilometragemExcedenteFaixaDois() {
        // 1 diária, km 250 => excedente 150 *1.00 =150
        // total 120+150=270
        BigDecimal esperado = new BigDecimal("270.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                250, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void quilometragemExcedenteFaixaTres() {
        // 1 diária, km 500 => excedente 400 *1.50 =600
        // total 120+600=720
        BigDecimal esperado = new BigDecimal("720.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                500, 0, TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- Seguro ----------
    @Test
    void seguroBasico() {
        // 2 diárias ECONOMICO =240 + 2*25=50 => 290
        BigDecimal esperado = new BigDecimal("290.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2,
                0, 0, TipoSeguro.BASICO, false));
    }

    @Test
    void seguroCompleto() {
        // 3 diárias INTERMEDIARIO =540 + 3*45=135 => 675
        BigDecimal esperado = new BigDecimal("648.00"); // AJUSTE: oráculo original 675.00 (ver registro.md)
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 3,
                0, 0, TipoSeguro.COMPLETO, false));
    }

    // ---------- Atraso ----------
    @Test
    void atrasoIsento() {
        // 1 diária SUV =280, atraso 1h => still 280
        BigDecimal esperado = new BigDecimal("280.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1,
                0, 1, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void atrasoPorHoraDuasHoras() {
        // 1 diária ECONOMICO 120 + 2h *20%*120 = 48 => 168
        BigDecimal esperado = new BigDecimal("168.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                0, 2, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void atrasoPorHoraTresHoras() {
        // 1 diária 120 + 3*0.2*120 = 72 => 192
        BigDecimal esperado = new BigDecimal("192.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                0, 3, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    void atrasoFixoQuatroHoras() {
        // 1 diária 120 + 120 = 240
        BigDecimal esperado = new BigDecimal("240.00");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                0, 4, TipoSeguro.SEM_SEGURO, false));
    }

    // ---------- Caso complexo combinando tudo ----------
    @Test
    void casoComplexo() {
        // Categoria SUV (280), 8 diárias, nível OURO, sem atraso anterior, km 1200, seguro COMPLETO, atraso 2h
        // Diárias brutas: 8*280 = 2240
        // Desconto duração (7-14) 10% => 224
        // Valor após duracao: 2016
        // Fidelidade OURO (>=5, sem atraso) 10% => 201.60
        // Diárias finais: 1814.40
        // Franquia km: 8*100 = 800, excedente = 400 -> tarifa 1.50 => 600
        // Seguro: 8*45 = 360
        // Atraso 2h: 20%*280*2 = 112
        // Total = 1814.40 + 600 + 360 + 112 = 2886.40
        BigDecimal esperado = new BigDecimal("2886.40");
        assertEquals(esperado, calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.OURO, 8,
                1200, 2, TipoSeguro.COMPLETO, false));
    }

    // ---------- Verifica escala 2 ----------
    @Test
    void verificaEscalaDoResultado() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1,
                0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(2, total.scale());
        // AJUSTE: removida assercao com BigDecimal.roundingMode(), metodo inexistente (ver registro.md)
    }
}