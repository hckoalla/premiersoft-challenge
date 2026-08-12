package com.serasa.desafio.core;

import com.serasa.desafio.core.enums.StatusBalanca;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class SessaoBalancaTest {

    @Test
    void iniciaOciosaSemPlaca() {
        SessaoBalanca sessao = new SessaoBalanca();

        assertThat(sessao.getStatus()).isEqualTo(StatusBalanca.OCIOSA);
        assertThat(sessao.getPlaca()).isNull();
    }

    @Test
    void janelaSoFicaCompletaComVinteLeituras() {
        SessaoBalanca sessao = new SessaoBalanca();
        for (int i = 0; i < 19; i++) sessao.adicionar(1000);

        assertThat(sessao.janelaCompleta()).isFalse();

        sessao.adicionar(1000);

        assertThat(sessao.janelaCompleta()).isTrue();
    }

    @Test
    void janelaDeslizaDescartandoALeituraMaisAntiga() {
        SessaoBalanca sessao = new SessaoBalanca();
        for (int i = 0; i < 20; i++) sessao.adicionar(0);

        sessao.adicionar(2000); // 21a leitura: descarta um dos zeros

        assertThat(sessao.media()).isCloseTo(100.0, within(0.01)); // 19 zeros + 2000, media de 20
    }

    @Test
    void desvioPadraoZeroQuandoTodasAsLeiturasSaoIguais() {
        SessaoBalanca sessao = new SessaoBalanca();
        for (int i = 0; i < 20; i++) sessao.adicionar(32000);

        assertThat(sessao.desvioPadrao()).isEqualTo(0.0);
    }

    @Test
    void desvioPadraoCresceComAOscilacao() {
        SessaoBalanca estavel = new SessaoBalanca();
        SessaoBalanca oscilando = new SessaoBalanca();
        for (int i = 0; i < 20; i++) {
            estavel.adicionar(32000);
            oscilando.adicionar(i % 2 == 0 ? 31000 : 33000);
        }

        assertThat(oscilando.desvioPadrao()).isGreaterThan(estavel.desvioPadrao());
    }

    @Test
    void reiniciarLimpaJanelaPlacaEStatus() {
        SessaoBalanca sessao = new SessaoBalanca();
        sessao.setPlaca("ABC1D23");
        sessao.setStatus(StatusBalanca.ESTAVEL);
        sessao.adicionar(32000);

        sessao.reiniciar();

        assertThat(sessao.getStatus()).isEqualTo(StatusBalanca.OCIOSA);
        assertThat(sessao.getPlaca()).isNull();
        assertThat(sessao.janelaCompleta()).isFalse();
    }
}
