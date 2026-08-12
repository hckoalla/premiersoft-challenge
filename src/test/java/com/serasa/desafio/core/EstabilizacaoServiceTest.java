package com.serasa.desafio.core;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class EstabilizacaoServiceTest {

    private EstabilizacaoService service;
    private Logger logger;
    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {
        service = new EstabilizacaoService();
        logger = (Logger) LoggerFactory.getLogger(EstabilizacaoService.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        logger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(logAppender);
    }

    @Test
    void naoEstabilizaEnquantoOscilacaoFicaAcimaDoLimite() {
        for (int i = 0; i < 25; i++) {
            double peso = 30000 + (i % 2 == 0 ? 500 : -500);
            service.processarLeitura("BAL-01", "ABC1D23", peso);
        }

        assertThat(logAppender.list).isEmpty();
    }

    @Test
    void estabilizaUmaUnicaVezQuandoOscilacaoFicaDentroDoLimite() {
        estabilizarBalanca("BAL-01", "ABC1D23", 32000);

        assertThat(logAppender.list).hasSize(1);
        assertThat(logAppender.list.get(0).getFormattedMessage())
            .contains("BAL-01")
            .contains("ABC1D23");
    }

    @Test
    void ignoraLeiturasExtrasDepoisDeEstabilizarAteOCaminhaoSair() {
        estabilizarBalanca("BAL-01", "ABC1D23", 32000);

        for (int i = 0; i < 10; i++) {
            service.processarLeitura("BAL-01", "ABC1D23", 32000 + i);
        }

        assertThat(logAppender.list).hasSize(1);
    }

    @Test
    void liberaABalancaQuandoPesoCaiEPermiteEstabilizarDeNovo() {
        estabilizarBalanca("BAL-01", "ABC1D23", 32000);
        service.processarLeitura("BAL-01", "ABC1D23", 0);

        estabilizarBalanca("BAL-01", "XYZ9K88", 41000);

        assertThat(logAppender.list).hasSize(2);
        assertThat(logAppender.list.get(1).getFormattedMessage()).contains("XYZ9K88");
    }

    @Test
    void pesoAbaixoDoLimiteDePresencaNuncaEstabiliza() {
        for (int i = 0; i < 30; i++) {
            service.processarLeitura("BAL-01", "ABC1D23", 10);
        }

        assertThat(logAppender.list).isEmpty();
    }

    @Test
    void balancasConcorrentesEstabilizamDeFormaIndependenteSemInterferencia() throws InterruptedException {
        int numBalancas = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numBalancas);
        CountDownLatch latch = new CountDownLatch(numBalancas);

        for (int b = 0; b < numBalancas; b++) {
            String idBalanca = "BAL-" + b;
            String placa = "PLACA" + b;
            double pesoBase = 10000 + b * 1000;
            executor.submit(() -> {
                try {
                    estabilizarBalanca(idBalanca, placa, pesoBase);
                } finally {
                    latch.countDown();
                }
            });
        }

        assertThat(latch.await(5, TimeUnit.SECONDS)).isTrue();
        executor.shutdown();

        assertThat(logAppender.list).hasSize(numBalancas);
    }

    private void estabilizarBalanca(String idBalanca, String placa, double pesoBase) {
        for (int i = 0; i < 20; i++) {
            service.processarLeitura(idBalanca, placa, pesoBase + (i % 2 == 0 ? 0.5 : -0.5));
        }
    }
}
