package com.serasa.desafio.pesagem;

import com.serasa.desafio.cadastros.Balanca;
import com.serasa.desafio.cadastros.BalancaRepository;
import com.serasa.desafio.cadastros.Caminhao;
import com.serasa.desafio.cadastros.Filial;
import com.serasa.desafio.cadastros.TipoGrao;
import com.serasa.desafio.cadastros.TransacaoTransporte;
import com.serasa.desafio.cadastros.TransacaoTransporteRepository;
import com.serasa.desafio.core.dto.PesagemEstabilizadaDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PersistenciaPesagemServiceTest {

    @Mock
    private PesagemRepository pesagemRepository;

    @Mock
    private BalancaRepository balancaRepository;

    @Mock
    private TransacaoTransporteRepository transacaoRepository;

    private PersistenciaPesagemService service;

    private Balanca balanca;
    private TransacaoTransporte transacao;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PersistenciaPesagemService(pesagemRepository, balancaRepository, transacaoRepository);

        Filial filial = new Filial("Matriz", "Sao Paulo", "SP");
        Caminhao caminhao = new Caminhao("ABC1D23");
        TipoGrao tipoGrao = new TipoGrao("Soja", 180.0);
        balanca = new Balanca("BAL-01", 500.0, filial);
        transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
    }

    @Test
    void aoEstabilizarComBalancaETransacaoValidasCalculaEPersiste() {
        when(balancaRepository.findByCodigo("BAL-01")).thenReturn(Optional.of(balanca));
        when(transacaoRepository.findByCaminhao_PlacaAndDataHoraFimIsNull("ABC1D23")).thenReturn(Optional.of(transacao));
        when(pesagemRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Instant dataHora = Instant.now();
        service.aoEstabilizar(new PesagemEstabilizadaDto("BAL-01", "ABC1D23", 32500.0, dataHora));

        ArgumentCaptor<Pesagem> captor = ArgumentCaptor.forClass(Pesagem.class);
        verify(pesagemRepository).save(captor.capture());
        Pesagem pesagem = captor.getValue();

        assertThat(pesagem.getBalanca()).isSameAs(balanca);
        assertThat(pesagem.getTransacaoTransporte()).isSameAs(transacao);
        assertThat(pesagem.getPesoBrutoEstabilizado()).isEqualTo(32500.0);
        assertThat(pesagem.getTara()).isEqualTo(500.0);
        assertThat(pesagem.getPesoLiquido()).isEqualTo(32000.0);
        assertThat(pesagem.getCustoDaCarga()).isCloseTo(5760.0, within(0.001));
        assertThat(pesagem.getDataHora()).isEqualTo(dataHora);
    }

    @Test
    void aoEstabilizarFechaATransacaoDeTransporte() {
        when(balancaRepository.findByCodigo("BAL-01")).thenReturn(Optional.of(balanca));
        when(transacaoRepository.findByCaminhao_PlacaAndDataHoraFimIsNull("ABC1D23")).thenReturn(Optional.of(transacao));
        when(pesagemRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        service.aoEstabilizar(new PesagemEstabilizadaDto("BAL-01", "ABC1D23", 32500.0, Instant.now()));

        assertThat(transacao.isFechada()).isTrue();
        verify(transacaoRepository).save(transacao);
    }

    @Test
    void aoEstabilizarComBalancaNaoCadastradaNaoPersisteNemFecha() {
        when(balancaRepository.findByCodigo("BAL-99")).thenReturn(Optional.empty());

        service.aoEstabilizar(new PesagemEstabilizadaDto("BAL-99", "ABC1D23", 32500.0, Instant.now()));

        verify(pesagemRepository, never()).save(any());
        verify(transacaoRepository, never()).save(any());
    }

    @Test
    void aoEstabilizarSemTransacaoAbertaNaoPersiste() {
        when(balancaRepository.findByCodigo("BAL-01")).thenReturn(Optional.of(balanca));
        when(transacaoRepository.findByCaminhao_PlacaAndDataHoraFimIsNull("ABC1D23")).thenReturn(Optional.empty());

        service.aoEstabilizar(new PesagemEstabilizadaDto("BAL-01", "ABC1D23", 32500.0, Instant.now()));

        verify(pesagemRepository, never()).save(any());
    }
}
