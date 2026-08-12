package com.serasa.desafio.services;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class CalculadoraMargemTest {

    private final CalculadoraMargem calculadora = new CalculadoraMargem();

    @Test
    void grãoMaisEscassoRecebeMargemMaxima() {
        double margem = calculadora.calcular(0.0, 0.0, 1000.0);

        assertThat(margem).isCloseTo(0.20, within(0.0001));
    }

    @Test
    void graoMaisAbundanteRecebeMargemMinima() {
        double margem = calculadora.calcular(1000.0, 0.0, 1000.0);

        assertThat(margem).isCloseTo(0.05, within(0.0001));
    }

    @Test
    void graoNoMeioInterpolaLinearmente() {
        double margem = calculadora.calcular(500.0, 0.0, 1000.0);

        assertThat(margem).isCloseTo(0.125, within(0.0001));
    }

    @Test
    void unicoGraoCadastradoRecebeMargemPadrao() {
        double margem = calculadora.calcular(300.0, 300.0, 300.0);

        assertThat(margem).isCloseTo(0.125, within(0.0001));
    }

    @Test
    void todosOsGraosEmpatadosRecebemMargemPadrao() {
        double margem = calculadora.calcular(500.0, 500.0, 500.0);

        assertThat(margem).isCloseTo(0.125, within(0.0001));
    }
}
