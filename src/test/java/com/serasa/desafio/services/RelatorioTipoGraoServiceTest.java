package com.serasa.desafio.services;

import com.serasa.desafio.entities.TipoGrao;
import com.serasa.desafio.repositories.AgregadoPesagemPorTipoGrao;
import com.serasa.desafio.repositories.PesagemRepository;
import com.serasa.desafio.repositories.TipoGraoRepository;
import com.serasa.desafio.services.dto.RelatorioTipoGraoDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.when;

class RelatorioTipoGraoServiceTest {

    @Mock
    private TipoGraoRepository tipoGraoRepository;

    @Mock
    private PesagemRepository pesagemRepository;

    private RelatorioTipoGraoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new RelatorioTipoGraoService(tipoGraoRepository, pesagemRepository);
    }

    private TipoGrao tipoGrao(Long id, String nome, double preco) {
        TipoGrao tipoGrao = new TipoGrao(nome, preco);
        ReflectionTestUtils.setField(tipoGrao, "id", id);
        return tipoGrao;
    }

    @Test
    void calculaQuantidadeDisponivelECustoAPartirDasPesagens() {
        when(tipoGraoRepository.findAll()).thenReturn(List.of(tipoGrao(1L, "Soja", 180.0)));
        when(pesagemRepository.agregarPorTipoGrao()).thenReturn(
            List.of(new AgregadoPesagemPorTipoGrao(1L, 32000.0, 5760.0)));

        List<RelatorioTipoGraoDto> relatorio = service.gerar();

        assertThat(relatorio).hasSize(1);
        RelatorioTipoGraoDto item = relatorio.get(0);
        assertThat(item.nome()).isEqualTo("Soja");
        assertThat(item.quantidadeDisponivel()).isEqualTo(32000.0);
        assertThat(item.custoTotalComprado()).isEqualTo(5760.0);
    }

    @Test
    void tipoDeGraoSemPesagemFicaComQuantidadeZero() {
        when(tipoGraoRepository.findAll()).thenReturn(List.of(tipoGrao(1L, "Trigo", 100.0)));
        when(pesagemRepository.agregarPorTipoGrao()).thenReturn(List.of());

        List<RelatorioTipoGraoDto> relatorio = service.gerar();

        assertThat(relatorio.get(0).quantidadeDisponivel()).isEqualTo(0.0);
        assertThat(relatorio.get(0).custoTotalComprado()).isEqualTo(0.0);
    }

    @Test
    void graoMaisEscassoRecebeMargemMaximaEPrecoVendaCoerente() {
        when(tipoGraoRepository.findAll()).thenReturn(List.of(
            tipoGrao(1L, "Soja", 180.0),
            tipoGrao(2L, "Milho", 100.0)));
        when(pesagemRepository.agregarPorTipoGrao()).thenReturn(List.of(
            new AgregadoPesagemPorTipoGrao(1L, 100.0, 18.0),
            new AgregadoPesagemPorTipoGrao(2L, 1000.0, 100.0)));

        List<RelatorioTipoGraoDto> relatorio = service.gerar();

        RelatorioTipoGraoDto soja = relatorio.stream().filter(r -> r.nome().equals("Soja")).findFirst().orElseThrow();
        RelatorioTipoGraoDto milho = relatorio.stream().filter(r -> r.nome().equals("Milho")).findFirst().orElseThrow();

        assertThat(soja.margemAplicada()).isCloseTo(0.20, within(0.0001));
        assertThat(milho.margemAplicada()).isCloseTo(0.05, within(0.0001));
        assertThat(soja.precoVendaSugerido()).isCloseTo(180.0 * 1.20, within(0.0001));
        assertThat(milho.precoVendaSugerido()).isCloseTo(100.0 * 1.05, within(0.0001));
    }

    @Test
    void tiposEmpatadosRecebemMargemPadrao() {
        when(tipoGraoRepository.findAll()).thenReturn(List.of(tipoGrao(1L, "Soja", 180.0)));
        when(pesagemRepository.agregarPorTipoGrao()).thenReturn(
            List.of(new AgregadoPesagemPorTipoGrao(1L, 500.0, 90.0)));

        List<RelatorioTipoGraoDto> relatorio = service.gerar();

        assertThat(relatorio.get(0).margemAplicada()).isCloseTo(0.125, within(0.0001));
    }
}
