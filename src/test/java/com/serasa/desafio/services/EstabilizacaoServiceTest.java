package com.serasa.desafio.services;

import com.serasa.desafio.services.dto.PesagemEstabilizadaDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class EstabilizacaoServiceTest {

    @Mock
    private PesagemEstabilizadaListener listener;

    private EstabilizacaoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new EstabilizacaoService(listener);
    }

    @Test
    void naoEstabilizaEnquantoOscilacaoFicaAcimaDoLimite() {
        for (int i = 0; i < 25; i++) {
            double peso = 30000 + (i % 2 == 0 ? 500 : -500);
            service.processarLeitura("BAL-01", "ABC1D23", peso);
        }

        verify(listener, never()).aoEstabilizar(any());
    }

    @Test
    void estabilizaUmaUnicaVezQuandoOscilacaoFicaDentroDoLimite() {
        estabilizarBalanca("BAL-01", "ABC1D23", 32000);

        ArgumentCaptor<PesagemEstabilizadaDto> captor = ArgumentCaptor.forClass(PesagemEstabilizadaDto.class);
        verify(listener, times(1)).aoEstabilizar(captor.capture());
        assertThat(captor.getValue().idBalanca()).isEqualTo("BAL-01");
        assertThat(captor.getValue().placa()).isEqualTo("ABC1D23");
    }

    @Test
    void ignoraLeiturasExtrasDepoisDeEstabilizarAteOCaminhaoSair() {
        estabilizarBalanca("BAL-01", "ABC1D23", 32000);

        for (int i = 0; i < 10; i++) {
            service.processarLeitura("BAL-01", "ABC1D23", 32000 + i);
        }

        verify(listener, times(1)).aoEstabilizar(any());
    }

    @Test
    void liberaABalancaQuandoPesoCaiEPermiteEstabilizarDeNovo() {
        estabilizarBalanca("BAL-01", "ABC1D23", 32000);
        service.processarLeitura("BAL-01", "ABC1D23", 0);

        estabilizarBalanca("BAL-01", "XYZ9K88", 41000);

        verify(listener, times(2)).aoEstabilizar(any());
    }

    @Test
    void pesoAbaixoDoLimiteDePresencaNuncaEstabiliza() {
        for (int i = 0; i < 30; i++) {
            service.processarLeitura("BAL-01", "ABC1D23", 10);
        }

        verify(listener, never()).aoEstabilizar(any());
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

        verify(listener, times(numBalancas)).aoEstabilizar(any());
    }

    private void estabilizarBalanca(String idBalanca, String placa, double pesoBase) {
        for (int i = 0; i < 20; i++) {
            service.processarLeitura(idBalanca, placa, pesoBase + (i % 2 == 0 ? 0.5 : -0.5));
        }
    }
}
