package com.serasa.desafio.services;

import com.serasa.desafio.entities.Caminhao;
import com.serasa.desafio.entities.Filial;
import com.serasa.desafio.entities.Pesagem;
import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.entities.TransacaoTransporte;
import com.serasa.desafio.repositories.PesagemRepository;
import com.serasa.desafio.repositories.TransacaoTransporteRepository;
import com.serasa.desafio.services.dto.RelatorioRastreabilidadeCaminhaoDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RelatorioRastreabilidadeCaminhaoServiceTest {

    @Mock
    private TransacaoTransporteRepository transacaoTransporteRepository;

    @Mock
    private PesagemRepository pesagemRepository;

    private RelatorioRastreabilidadeCaminhaoService service;

    private Caminhao caminhao;
    private TipoGrao tipoGrao;
    private Filial filial;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new RelatorioRastreabilidadeCaminhaoService(transacaoTransporteRepository, pesagemRepository);

        caminhao = new Caminhao("ABC1D23");
        ReflectionTestUtils.setField(caminhao, "id", 1L);
        tipoGrao = new TipoGrao("Soja", 180.5);
        ReflectionTestUtils.setField(tipoGrao, "id", 2L);
        filial = new Filial("Matriz", "Sao Paulo", "SP");
        ReflectionTestUtils.setField(filial, "id", 3L);
    }

    private TransacaoTransporte transacao(Long id) {
        TransacaoTransporte transacao = new TransacaoTransporte(caminhao, tipoGrao, filial);
        ReflectionTestUtils.setField(transacao, "id", id);
        return transacao;
    }

    @Test
    void transacaoFechadaComPesagemTrazTudoPreenchido() {
        TransacaoTransporte fechada = transacao(10L);
        fechada.fechar();
        Pesagem pesagem = new Pesagem(fechada, null, 1500.0, 500.0, 1000.0, Instant.now(), 180.0);
        when(transacaoTransporteRepository.findByCaminhao_PlacaOrderByDataHoraInicioAsc("ABC1D23"))
            .thenReturn(List.of(fechada));
        when(pesagemRepository.findByTransacaoTransporte_IdIn(List.of(10L))).thenReturn(List.of(pesagem));

        List<RelatorioRastreabilidadeCaminhaoDto> relatorio = service.gerar("ABC1D23");

        assertThat(relatorio).hasSize(1);
        RelatorioRastreabilidadeCaminhaoDto item = relatorio.get(0);
        assertThat(item.tipoGraoNome()).isEqualTo("Soja");
        assertThat(item.filialOrigemNome()).isEqualTo("Matriz");
        assertThat(item.dataHoraFim()).isNotNull();
        assertThat(item.pesagem()).isNotNull();
        assertThat(item.pesagem().pesoLiquido()).isEqualTo(1000.0);
        assertThat(item.pesagem().custoDaCarga()).isEqualTo(180.0);
    }

    @Test
    void transacaoAbertaSemPesagemTrazDataHoraFimEPesagemNulos() {
        TransacaoTransporte aberta = transacao(11L);
        when(transacaoTransporteRepository.findByCaminhao_PlacaOrderByDataHoraInicioAsc("ABC1D23"))
            .thenReturn(List.of(aberta));
        when(pesagemRepository.findByTransacaoTransporte_IdIn(List.of(11L))).thenReturn(List.of());

        List<RelatorioRastreabilidadeCaminhaoDto> relatorio = service.gerar("ABC1D23");

        assertThat(relatorio).hasSize(1);
        assertThat(relatorio.get(0).dataHoraFim()).isNull();
        assertThat(relatorio.get(0).pesagem()).isNull();
    }

    @Test
    void caminhaoSemHistoricoRetornaListaVaziaSemConsultarPesagens() {
        when(transacaoTransporteRepository.findByCaminhao_PlacaOrderByDataHoraInicioAsc("ZZZ0000"))
            .thenReturn(List.of());

        List<RelatorioRastreabilidadeCaminhaoDto> relatorio = service.gerar("ZZZ0000");

        assertThat(relatorio).isEmpty();
        verify(pesagemRepository, never()).findByTransacaoTransporte_IdIn(anyList());
    }
}
